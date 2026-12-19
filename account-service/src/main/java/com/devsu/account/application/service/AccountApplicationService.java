package com.devsu.account.application.service;

import com.devsu.account.application.port.out.AccountTransactionPort;
import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.Transaction;

import com.devsu.account.application.dto.request.CreateAccountRequest;
import com.devsu.account.application.dto.request.RegisterMovementRequest;
import com.devsu.account.application.dto.request.UpdateAccountRequest;
import com.devsu.account.application.dto.response.AccountResponse;
import com.devsu.account.application.dto.response.AccountStatementItemResponse;
import com.devsu.account.application.dto.response.AccountStatementResponse;
import com.devsu.account.application.dto.response.MovementResponse;

import com.devsu.account.application.exception.AccountNotFoundException;
import com.devsu.account.application.exception.CustomerInactiveException;
import com.devsu.account.application.exception.CustomerNotFoundException;
import com.devsu.account.application.exception.DuplicateAccountException;
import com.devsu.account.application.exception.InvalidDateRangeException;

import com.devsu.account.application.port.in.CreateAccountUseCase;
import com.devsu.account.application.port.in.GenerateAccountStatementUseCase;
import com.devsu.account.application.port.in.GetAccountMovementsUseCase;
import com.devsu.account.application.port.in.GetAccountUseCase;
import com.devsu.account.application.port.in.GetAllAccountsUseCase;
import com.devsu.account.application.port.in.RegisterMovementUseCase;
import com.devsu.account.application.port.in.UpdateAccountUseCase;
import com.devsu.account.application.port.out.AccountRepositoryPort;
import com.devsu.account.application.port.out.CustomerQueryPort;
import com.devsu.account.application.port.out.TransactionRepositoryPort;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AccountApplicationService implements
        CreateAccountUseCase,
        GetAccountUseCase,
        GetAllAccountsUseCase,
        UpdateAccountUseCase,
        RegisterMovementUseCase,
        GetAccountMovementsUseCase,
        GenerateAccountStatementUseCase {

    private final AccountRepositoryPort accountRepository;
    private final TransactionRepositoryPort movementRepository;
    private final CustomerQueryPort customerQuery;
    private final AccountTransactionPort movementTransaction;
    private final Clock clock;

    public AccountApplicationService(
            AccountRepositoryPort accountRepository,
            TransactionRepositoryPort movementRepository,
            AccountTransactionPort movementTransaction,
            CustomerQueryPort customerQuery,
            Clock clock
    ) {
        this.accountRepository = accountRepository;
        this.movementRepository = movementRepository;
        this.movementTransaction = movementTransaction;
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
    public MovementResponse register(
            String numeroCuenta,
            RegisterMovementRequest request
    ) {
        if (request.tipo() == null) {
            throw new IllegalArgumentException(
                    "El tipo de movimiento es obligatorio"
            );
        }

        LocalDateTime fecha = LocalDateTime.now(clock);

        Transaction savedMovement = movementTransaction.execute(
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

        return toMovementResponse(numeroCuenta, savedMovement);
    }

    @Override
    public List<MovementResponse> getByAccount(String numeroCuenta) {

        findAccount(numeroCuenta);

        return movementRepository.findByAccount(numeroCuenta)
                .stream()
                .map(movimiento ->
                        toMovementResponse(numeroCuenta, movimiento)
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
                            List<MovementResponse> movements =
                                    movementRepository
                                            .findByAccountAndDateRange(
                                                    cuenta.getNumeroCuenta(),
                                                    inicio,
                                                    finExclusivo
                                            )
                                            .stream()
                                            .map(movimiento ->
                                                    toMovementResponse(
                                                            cuenta.getNumeroCuenta(),
                                                            movimiento
                                                    )
                                            )
                                            .toList();

                            return new AccountStatementItemResponse(
                                    cuenta.getNumeroCuenta(),
                                    cuenta.getTipoCuenta().name(),
                                    cuenta.getSaldoActual(),
                                    movements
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

    private MovementResponse toMovementResponse(
            String numeroCuenta,
            Transaction transaction
    ) {
        return new MovementResponse(
                transaction.getId(),
                numeroCuenta,
                transaction.getFecha(),
                transaction.getTipo(),
                transaction.getValor(),
                transaction.getSaldo()
        );
    }
}
