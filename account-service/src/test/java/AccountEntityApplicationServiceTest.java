import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.Transaction;
import com.devsu.account.domain.model.AccountType;
import com.devsu.account.domain.model.TransactionType;
import com.devsu.account.domain.exception.InsufficientFundsException;

import com.devsu.account.application.dto.request.CreateAccountRequest;
import com.devsu.account.application.dto.request.RegisterMovementRequest;
import com.devsu.account.application.exception.AccountNotFoundException;
import com.devsu.account.application.exception.CustomerInactiveException;
import com.devsu.account.application.exception.CustomerNotFoundException;
import com.devsu.account.application.port.out.AccountTransactionPort;
import com.devsu.account.application.port.out.AccountRepositoryPort;
import com.devsu.account.application.port.out.CustomerQueryPort;
import com.devsu.account.application.port.out.TransactionRepositoryPort;
import com.devsu.account.application.service.AccountApplicationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.eq;

class AccountEntityApplicationServiceTest {

    private AccountRepositoryPort accountRepository;
    private TransactionRepositoryPort movementRepository;
    private AccountTransactionPort movementTransaction;
    private CustomerQueryPort customerQuery;

    private AccountApplicationService service;

    @BeforeEach
    void setUp() {
        accountRepository = mock(AccountRepositoryPort.class);
        movementRepository = mock(TransactionRepositoryPort.class);
        movementTransaction = mock(AccountTransactionPort.class);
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

        when(movementTransaction.execute(
                eq("478758"),
                any()
        )).thenAnswer(invocation -> {
            Function<Account, Transaction> operation =
                    invocation.getArgument(1);

            return operation.apply(account);
        });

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

        verify(movementTransaction).execute(eq("478758"), any());
    }

    @Test
    void shouldRegisterWithdrawalSuccessfully() {
        Account account = createAccount();

        when(movementTransaction.execute(
                eq("478758"),
                any()
        )).thenAnswer(invocation -> {
            Function<Account, Transaction> operation =
                    invocation.getArgument(1);

            return operation.apply(account);
        });

        var response = service.register(
                "478758",
                new RegisterMovementRequest(
                        TransactionType.RETIRO,
                        new BigDecimal("575.00")
                )
        );

        assertEquals(TransactionType.RETIRO, response.tipo());
        assertEquals(new BigDecimal("575.00"), response.valor());
        assertEquals(new BigDecimal("1425.00"), response.saldo());
        assertEquals(new BigDecimal("1425.00"), account.getSaldoActual());
    }

    @Test
    void shouldRejectWithdrawalWithoutBalance() {
        Account account = createAccount();

        when(movementTransaction.execute(
                eq("478758"),
                any()
        )).thenAnswer(invocation -> {
            Function<Account, Transaction> operation =
                    invocation.getArgument(1);

            return operation.apply(account);
        });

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

        assertEquals(
                new BigDecimal("2000.00"),
                account.getSaldoActual()
        );
    }

    @Test
    void shouldThrowWhenAccountDoesNotExist() {

        when(movementTransaction.execute(
                eq("999999"),
                any()
        )).thenThrow(new AccountNotFoundException("999999"));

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

        verify(movementTransaction).execute(eq("999999"), any());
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
