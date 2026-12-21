import com.devsu.account.domain.model.Account;
import com.devsu.account.domain.model.AccountType;
import com.devsu.account.domain.model.Transaction;
import com.devsu.account.domain.model.TransactionType;

import com.devsu.account.domain.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AccountEntityTest {

    private static final LocalDateTime FECHA =
            LocalDateTime.of(2026, 12, 17, 10, 0);

    @Test
    void shouldCreateAccountSuccessfully() {
        Account account = createAccount();

        assertEquals("478758", account.getNumeroCuenta());
        assertEquals(1L, account.getClienteId());
        assertEquals(AccountType.AHORROS, account.getTipoCuenta());
        assertEquals(new BigDecimal("2000.00"), account.getSaldoInicial());
        assertEquals(new BigDecimal("2000.00"), account.getSaldoActual());
        assertTrue(account.isEstado());
    }

    @Test
    void shouldRegisterDepositSuccessfully() {
        Account account = createAccount();

        Transaction transaction = account.registrarDeposito(
                new BigDecimal("300.00"),
                FECHA
        );

        assertEquals(
                new BigDecimal("2300.00"),
                account.getSaldoActual()
        );
        assertEquals(TransactionType.DEPOSITO, transaction.getTipo());
        assertEquals(new BigDecimal("300.00"), transaction.getValor());
        assertEquals(new BigDecimal("2300.00"), transaction.getSaldo());
    }

    @Test
    void shouldRegisterWithdrawalSuccessfully() {
        Account account = createAccount();

        Transaction transaction = account.registrarRetiro(
                new BigDecimal("575.00"),
                FECHA
        );

        assertEquals(
                new BigDecimal("1425.00"),
                account.getSaldoActual()
        );
        assertEquals(TransactionType.RETIRO, transaction.getTipo());
        assertEquals(new BigDecimal("1425.00"), transaction.getSaldo());
    }

    @Test
    void shouldRejectWithdrawalWithoutAvailableBalance() {
        Account account = createAccount();

        InsufficientFundsException exception = assertThrows(
                InsufficientFundsException.class,
                () -> account.registrarRetiro(
                        new BigDecimal("2500.00"),
                        FECHA
                )
        );

        assertEquals("Saldo no disponible", exception.getMessage());

        assertEquals(
                new BigDecimal("2000.00"),
                account.getSaldoActual()
        );
    }

    @Test
    void shouldRejectZeroOrNegativeTransaction() {
        Account account = createAccount();

        assertThrows(
                RuntimeException.class,
                () -> account.registrarDeposito(
                        BigDecimal.ZERO,
                        FECHA
                )
        );

        assertThrows(
                RuntimeException.class,
                () -> account.registrarRetiro(
                        new BigDecimal("-100.00"),
                        FECHA
                )
        );

        assertEquals(
                new BigDecimal("2000.00"),
                account.getSaldoActual()
        );
    }

    @Test
    void shouldRejectTransactionsOnInactiveAccount() {
        Account account = createAccount();
        account.desactivar();

        assertThrows(
                RuntimeException.class,
                () -> account.registrarDeposito(
                        new BigDecimal("100.00"),
                        FECHA
                )
        );

        assertEquals(
                new BigDecimal("2000.00"),
                account.getSaldoActual()
        );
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