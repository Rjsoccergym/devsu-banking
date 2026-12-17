import domain.model.Account;
import domain.model.Transaction;
import domain.model.AccountType;
import domain.model.TransactionType;
import domain.exception.InsufficientFundsException;

import application.dto.request.CreateAccountRequest;
import application.dto.request.RegisterMovementRequest;
import application.exception.AccountNotFoundException;
import application.exception.CustomerInactiveException;
import application.exception.CustomerNotFoundException;
import application.port.out.AccountMovementTransactionPort;
import application.port.out.AccountRepositoryPort;
import application.port.out.CustomerQueryPort;
import application.port.out.MovementRepositoryPort;
import application.service.AccountApplicationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.never;

class AccountApplicationServiceTest {

    private AccountRepositoryPort accountRepository;
    private MovementRepositoryPort movementRepository;
    private AccountMovementTransactionPort movementTransaction;
    private CustomerQueryPort customerQuery;

    private AccountApplicationService service;

    @BeforeEach
    void setUp() {
        accountRepository = mock(AccountRepositoryPort.class);
        movementRepository = mock(MovementRepositoryPort.class);
        movementTransaction = mock(AccountMovementTransactionPort.class);
        customerQuery = mock(CustomerQueryPort.class);

        Clock clock = Clock.fixed(
                Instant.parse("2026-12-17T15:00:00Z"),
                ZoneId.of("America/Bogota")
        );

        service = new AccountApplicationService(
                accountRepository,
                movementRepository,
                movementTransaction,
                customerQuery,
                clock
        );
    }

    @Test
    void shouldRegisterDepositSuccessfully() {
        Account account = createAccount();

        when(accountRepository.findByNumber("478758"))
                .thenReturn(Optional.of(account));

        when(movementTransaction.saveMovement(
                any(Account.class),
                any(Transaction.class)
        )).thenAnswer(invocation -> invocation.getArgument(1));

        var response = service.register(
                "478758",
                new RegisterMovementRequest(
                        TransactionType.DEPOSITO,
                        new BigDecimal("300.00")
                )
        );

        assertEquals(TransactionType.DEPOSITO, response.tipo());
        assertEquals(new BigDecimal("300.00"), response.valor());
        assertEquals(new BigDecimal("2300.00"), response.saldo());
        assertEquals(new BigDecimal("2300.00"), account.getSaldoActual());

        verify(movementTransaction).saveMovement(
                any(Account.class),
                any(Transaction.class)
        );
    }

    @Test
    void shouldRegisterWithdrawalSuccessfully() {
        Account account = createAccount();

        when(accountRepository.findByNumber("478758"))
                .thenReturn(Optional.of(account));

        when(movementTransaction.saveMovement(
                any(Account.class),
                any(Transaction.class)
        )).thenAnswer(invocation -> invocation.getArgument(1));

        var response = service.register(
                "478758",
                new RegisterMovementRequest(
                        TransactionType.RETIRO,
                        new BigDecimal("575.00")
                )
        );

        assertEquals(TransactionType.RETIRO, response.tipo());
        assertEquals(new BigDecimal("1425.00"), response.saldo());
        assertEquals(new BigDecimal("1425.00"), account.getSaldoActual());
    }

    @Test
    void shouldRejectWithdrawalWithoutBalance() {
        Account account = createAccount();

        when(accountRepository.findByNumber("478758"))
                .thenReturn(Optional.of(account));

        assertThrows(
                InsufficientFundsException.class,
                () -> service.register(
                        "478758",
                        new RegisterMovementRequest(
                                TransactionType.RETIRO,
                                new BigDecimal("2500.00")
                        )
                )
        );

        assertEquals(new BigDecimal("2000.00"), account.getSaldoActual());

        verifyNoInteractions(movementTransaction);
    }

    @Test
    void shouldThrowWhenAccountDoesNotExist() {
        when(accountRepository.findByNumber("999999"))
                .thenReturn(Optional.empty());

        assertThrows(
                AccountNotFoundException.class,
                () -> service.register(
                        "999999",
                        new RegisterMovementRequest(
                                TransactionType.DEPOSITO,
                                new BigDecimal("100.00")
                        )
                )
        );

        verifyNoInteractions(movementTransaction);
    }

    @Test
    void shouldRejectCreationWhenCustomerDoesNotExist() {
        when(accountRepository.existsByNumber("478758"))
                .thenReturn(false);

        when(customerQuery.findById(1L))
                .thenReturn(Optional.empty());

        var command = new CreateAccountRequest(
                "478758",
                1L,
                AccountType.AHORROS,
                new BigDecimal("2000.00"),
                true
        );

        assertThrows(
                CustomerNotFoundException.class,
                () -> service.create(command)
        );

        verify(accountRepository, never()).save(any());
    }

    @Test
    void shouldRejectCreationWhenCustomerIsInactive() {
        when(accountRepository.existsByNumber("478758"))
                .thenReturn(false);

        when(customerQuery.findById(1L))
                .thenReturn(Optional.of(
                        new CustomerQueryPort.CustomerData(
                                1L,
                                "Jose Lema",
                                "1234567890",
                                false
                        )
                ));

        var command = new CreateAccountRequest(
                "478758",
                1L,
                AccountType.AHORROS,
                new BigDecimal("2000.00"),
                true
        );

        assertThrows(
                CustomerInactiveException.class,
                () -> service.create(command)
        );

        verify(accountRepository, never()).save(any());
    }

    private Account createAccount() {
        return new Account(
                "478758",
                1L,
                AccountType.AHORROS,
                new BigDecimal("2000.00"),
                true
        );
    }
}
