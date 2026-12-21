package com.devsu.account.application.service;

import com.devsu.account.application.dto.response.AccountResponse;
import com.devsu.account.application.dto.response.TransactionResponse;
import com.devsu.account.application.dto.response.TransactionReversalResponse;
import com.devsu.account.application.dto.response.TransactionCorrectionResponse;
import com.devsu.account.application.dto.response.AccountStatementResponse;
import com.devsu.account.application.dto.response.AccountStatementItemResponse;

import com.devsu.account.application.exception.AccountNotFoundException;
import com.devsu.account.application.exception.InvalidDateRangeException;
import com.devsu.account.application.exception.DuplicateAccountException;
import com.devsu.account.application.exception.CustomerNotFoundException;
import com.devsu.account.application.exception.CustomerInactiveException;
import com.devsu.account.application.exception.TransactionNotFoundException;
import com.devsu.account.application.exception.TransactionAlreadyProcessedException;

import com.devsu.account.application.port.in.*;
import com.devsu.account.application.port.out.AccountTransactionPort;
import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.Transaction;

import com.devsu.account.application.dto.request.CreateAccountRequest;
import com.devsu.account.application.dto.request.RegisterTransactionRequest;
import com.devsu.account.application.dto.request.UpdateAccountRequest;
import com.devsu.account.application.port.out.AccountRepositoryPort;
import com.devsu.account.application.port.out.CustomerQueryPort;
import com.devsu.account.application.port.out.TransactionRepositoryPort;
import com.devsu.account.domain.model.TransactionRecordType;
import com.devsu.account.domain.model.TransactionType;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AccountApplicationService implements
        CreateAccountUseCase,
        GetAccountUseCase,
        GetAllAccountsUseCase,
        UpdateAccountUseCase,
        RegisterTransactionUseCase,
        GetAccountTransactionsUseCase,
        GenerateAccountStatementUseCase,
        ReverseTransactionUseCase,
        CorrectTransactionUseCase {

    private final AccountRepositoryPort accountRepository;
    private final TransactionRepositoryPort transactionRepository;
    private final CustomerQueryPort customerQuery;
    private final AccountTransactionPort accountTransaction;
    private final Clock clock;

    public AccountApplicationService(
            AccountRepositoryPort accountRepository,
            TransactionRepositoryPort transactionRepository,
            AccountTransactionPort accountTransaction,
            CustomerQueryPort customerQuery,
            Clock clock
    ) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.accountTransaction = accountTransaction;
        this.customerQuery = customerQuery;
        this.clock = clock;
    }

    @Override
    public AccountResponse create(CreateAccountRequest request) {

        if (accountRepository.existsByNumber(request.numeroCuenta())) {
            throw new DuplicateAccountException(request.numeroCuenta());
        }

        var customer = customerQuery.findById(request.clienteId())
                .orElseThrow(() ->
                        new CustomerNotFoundException(request.clienteId())
                );

        if (!customer.estado()) {
            throw new CustomerInactiveException(request.clienteId());
        }

        Account account = new Account(
                request.numeroCuenta(),
                request.clienteId(),
                request.tipo(),
                request.saldoInicial(),
                request.estado()
        );

        return toAccountResponse(accountRepository.save(account));
    }

    @Override
    public AccountResponse getByNumber(String numeroCuenta) {
        return toAccountResponse(findAccount(numeroCuenta));
    }

    @Override
    public List<AccountResponse> getAll() {
        return accountRepository.findAll()
                .stream()
                .map(this::toAccountResponse)
                .toList();
    }

    @Override
    public AccountResponse update(
            String numeroCuenta,
            UpdateAccountRequest request
    ) {
        Account account = findAccount(numeroCuenta);

        account.actualizarTipo(request.tipo());

        if (request.estado()) {
            account.activar();
        } else {
            account.desactivar();
        }

        return toAccountResponse(accountRepository.save(account));
    }

    @Override
    public TransactionResponse register(
            String numeroCuenta,
            RegisterTransactionRequest request
    ) {
        if (request.tipo() == null) {
            throw new IllegalArgumentException(
                    "El tipo de movimiento es obligatorio"
            );
        }

        LocalDateTime fecha = LocalDateTime.now(clock);

        Transaction savedTransaction = accountTransaction.execute(
                numeroCuenta,
                account -> switch (request.tipo()) {
                    case DEPOSITO -> account.registrarDeposito(
                            request.valor(),
                            fecha
                    );
                    case RETIRO -> account.registrarRetiro(
                            request.valor(),
                            fecha
                    );
                }
        );

        return toTransactionResponse(numeroCuenta, savedTransaction);
    }

    @Override
    public List<TransactionResponse> getByAccount(String numeroCuenta) {

        findAccount(numeroCuenta);

        return transactionRepository.findByAccount(numeroCuenta)
                .stream()
                .map(movimiento ->
                        toTransactionResponse(numeroCuenta, movimiento)
                )
                .toList();
    }

    @Override
    public AccountStatementResponse generate(
            Long clienteId,
            LocalDate fechaDesde,
            LocalDate fechaHasta
    ) {
        if (clienteId == null
                || fechaDesde == null
                || fechaHasta == null
                || fechaDesde.isAfter(fechaHasta)) {
            throw new InvalidDateRangeException();
        }

        var customer = customerQuery.findById(clienteId)
                .orElseThrow(() ->
                        new CustomerNotFoundException(clienteId)
                );

        LocalDateTime inicio = fechaDesde.atStartOfDay();
        LocalDateTime finExclusivo = fechaHasta
                .plusDays(1)
                .atStartOfDay();

        List<AccountStatementItemResponse> accountStatements =
                accountRepository.findByClienteId(clienteId)
                        .stream()
                        .map(cuenta -> {
                            List<TransactionResponse> transactions =
                                    transactionRepository
                                            .findByAccountAndDateRange(
                                                    cuenta.getNumeroCuenta(),
                                                    inicio,
                                                    finExclusivo
                                            )
                                            .stream()
                                            .map(movimiento ->
                                                    toTransactionResponse(
                                                            cuenta.getNumeroCuenta(),
                                                            movimiento
                                                    )
                                            )
                                            .toList();

                            return new AccountStatementItemResponse(
                                    cuenta.getNumeroCuenta(),
                                    cuenta.getTipoCuenta().name(),
                                    cuenta.getSaldoActual(),
                                    transactions
                            );
                        })
                        .toList();

        return new AccountStatementResponse(
                customer.clienteId(),
                customer.nombre(),
                customer.identificacion(),
                fechaDesde,
                fechaHasta,
                accountStatements
        );
    }

    @Override
    public TransactionReversalResponse reverse(Long movimientoId) {

        String numeroCuenta = findAccountNumber(movimientoId);

        accountTransaction.executeMultiple(
                numeroCuenta,
                account -> {
                    Transaction original = findOriginalMovement(movimientoId);

                    boolean alreadyReversed =
                            transactionRepository.findByReferenceAndRecordType(
                                    movimientoId,
                                    TransactionRecordType.REVERSA
                            ).isPresent();

                    boolean alreadyCorrected =
                            transactionRepository.findByReferenceAndRecordType(
                                    movimientoId,
                                    TransactionRecordType.CORRECCION
                            ).isPresent();

                    if (alreadyReversed || alreadyCorrected) {
                        throw new TransactionAlreadyProcessedException(
                                movimientoId
                        );
                    }

                    Transaction reversal = account.registrarReversa(
                            getInverseType(original.getTipo()),
                            original.getValor(),
                            LocalDateTime.now(clock),
                            original.getId()
                    );

                    return List.of(reversal);
                }
        );

        Transaction original = findOriginalMovement(movimientoId);

        Transaction reversal = transactionRepository
                .findByReferenceAndRecordType(
                        movimientoId,
                        TransactionRecordType.REVERSA
                )
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No se encontró el movimiento de reversión generado"
                        )
                );

        return new TransactionReversalResponse(
                toTransactionResponse(numeroCuenta, original),
                toTransactionResponse(numeroCuenta, reversal)
        );
    }

    @Override
    public TransactionCorrectionResponse correct(
            Long movimientoId,
            RegisterTransactionRequest request
    ) {
        if (request == null
                || request.tipo() == null
                || request.valor() == null) {
            throw new IllegalArgumentException(
                    "El tipo y el valor de la corrección son obligatorios"
            );
        }

        String numeroCuenta = findAccountNumber(movimientoId);

        accountTransaction.executeMultiple(
                numeroCuenta,
                account -> {
                    Transaction original = findOriginalMovement(movimientoId);

                    boolean alreadyCorrected =
                            transactionRepository.findByReferenceAndRecordType(
                                    movimientoId,
                                    TransactionRecordType.CORRECCION
                            ).isPresent();

                    if (alreadyCorrected) {
                        throw new TransactionAlreadyProcessedException(
                                movimientoId
                        );
                    }

                    List<Transaction> transactions = new ArrayList<>();

                    Transaction reversal = transactionRepository
                            .findByReferenceAndRecordType(
                                    movimientoId,
                                    TransactionRecordType.REVERSA
                            )
                            .orElse(null);

                    if (reversal == null) {
                        reversal = account.registrarReversa(
                                getInverseType(original.getTipo()),
                                original.getValor(),
                                LocalDateTime.now(clock),
                                original.getId()
                        );

                        transactions.add(reversal);
                    }

                    Transaction correction = account.registrarCorreccion(
                            request.tipo(),
                            request.valor(),
                            LocalDateTime.now(clock),
                            original.getId()
                    );

                    transactions.add(correction);

                    return transactions;
                }
        );

        Transaction original = findOriginalMovement(movimientoId);

        Transaction reversal = transactionRepository
                .findByReferenceAndRecordType(
                        movimientoId,
                        TransactionRecordType.REVERSA
                )
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No se encontró la reversión del movimiento original"
                        )
                );

        Transaction correction = transactionRepository
                .findByReferenceAndRecordType(
                        movimientoId,
                        TransactionRecordType.CORRECCION
                )
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No se encontró el movimiento corregido"
                        )
                );

        return new TransactionCorrectionResponse(
                toTransactionResponse(numeroCuenta, original),
                toTransactionResponse(numeroCuenta, reversal),
                toTransactionResponse(numeroCuenta, correction)
        );
    }

    private String findAccountNumber(Long movimientoId) {
        return transactionRepository
                .findAccountNumberByMovementId(movimientoId)
                .orElseThrow(() ->
                        new TransactionNotFoundException(movimientoId)
                );
    }

    private Transaction findOriginalMovement(Long movimientoId) {
        Transaction transaction = transactionRepository.findById(movimientoId)
                .orElseThrow(() ->
                        new TransactionNotFoundException(movimientoId)
                );

        if (transaction.getTipoRegistro() != TransactionRecordType.ORIGINAL) {
            throw new TransactionAlreadyProcessedException(movimientoId);
        }

        return transaction;
    }

    private TransactionType getInverseType(TransactionType tipo) {
        return switch (tipo) {
            case DEPOSITO -> TransactionType.RETIRO;
            case RETIRO -> TransactionType.DEPOSITO;
        };
    }

    private Account findAccount(String numeroCuenta) {
        return accountRepository.findByNumber(numeroCuenta)
                .orElseThrow(() ->
                        new AccountNotFoundException(numeroCuenta)
                );
    }

    private AccountResponse toAccountResponse(Account account) {
        return new AccountResponse(
                account.getNumeroCuenta(),
                account.getClienteId(),
                account.getTipoCuenta(),
                account.getSaldoInicial(),
                account.getSaldoActual(),
                account.isEstado()
        );
    }

    private TransactionResponse toTransactionResponse(
            String numeroCuenta,
            Transaction transaction
    ) {
        return new TransactionResponse(
                transaction.getId(),
                numeroCuenta,
                transaction.getFecha(),
                transaction.getTipo(),
                transaction.getValor(),
                transaction.getSaldo()
        );
    }
}
