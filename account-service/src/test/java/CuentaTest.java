import domain.model.Cuenta;
import domain.model.TipoCuenta;
import domain.model.Movimiento;
import domain.model.TipoMovimiento;

import domain.exception.SaldoNoDisponibleException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CuentaTest {

    private static final LocalDateTime FECHA =
            LocalDateTime.of(2026, 12, 17, 10, 0);

    @Test
    void shouldCreateAccountSuccessfully() {
        Cuenta cuenta = createCuenta();

        assertEquals("478758", cuenta.getNumeroCuenta());
        assertEquals(1L, cuenta.getClienteId());
        assertEquals(TipoCuenta.AHORROS, cuenta.getTipoCuenta());
        assertEquals(new BigDecimal("2000.00"), cuenta.getSaldoInicial());
        assertEquals(new BigDecimal("2000.00"), cuenta.getSaldoActual());
        assertTrue(cuenta.isEstado());
    }

    @Test
    void shouldRegisterDepositSuccessfully() {
        Cuenta cuenta = createCuenta();

        Movimiento movimiento = cuenta.registrarDeposito(
                new BigDecimal("300.00"),
                FECHA
        );

        assertEquals(
                new BigDecimal("2300.00"),
                cuenta.getSaldoActual()
        );
        assertEquals(TipoMovimiento.DEPOSITO, movimiento.getTipo());
        assertEquals(new BigDecimal("300.00"), movimiento.getValor());
        assertEquals(new BigDecimal("2300.00"), movimiento.getSaldo());
    }

    @Test
    void shouldRegisterWithdrawalSuccessfully() {
        Cuenta cuenta = createCuenta();

        Movimiento movimiento = cuenta.registrarRetiro(
                new BigDecimal("575.00"),
                FECHA
        );

        assertEquals(
                new BigDecimal("1425.00"),
                cuenta.getSaldoActual()
        );
        assertEquals(TipoMovimiento.RETIRO, movimiento.getTipo());
        assertEquals(new BigDecimal("1425.00"), movimiento.getSaldo());
    }

    @Test
    void shouldRejectWithdrawalWithoutAvailableBalance() {
        Cuenta cuenta = createCuenta();

        SaldoNoDisponibleException exception = assertThrows(
                SaldoNoDisponibleException.class,
                () -> cuenta.registrarRetiro(
                        new BigDecimal("2500.00"),
                        FECHA
                )
        );

        assertEquals("Saldo no disponible", exception.getMessage());

        assertEquals(
                new BigDecimal("2000.00"),
                cuenta.getSaldoActual()
        );
    }

    @Test
    void shouldRejectZeroOrNegativeMovement() {
        Cuenta cuenta = createCuenta();

        assertThrows(
                RuntimeException.class,
                () -> cuenta.registrarDeposito(
                        BigDecimal.ZERO,
                        FECHA
                )
        );

        assertThrows(
                RuntimeException.class,
                () -> cuenta.registrarRetiro(
                        new BigDecimal("-100.00"),
                        FECHA
                )
        );

        assertEquals(
                new BigDecimal("2000.00"),
                cuenta.getSaldoActual()
        );
    }

    @Test
    void shouldRejectMovementsOnInactiveAccount() {
        Cuenta cuenta = createCuenta();
        cuenta.desactivar();

        assertThrows(
                RuntimeException.class,
                () -> cuenta.registrarDeposito(
                        new BigDecimal("100.00"),
                        FECHA
                )
        );

        assertEquals(
                new BigDecimal("2000.00"),
                cuenta.getSaldoActual()
        );
    }

    private Cuenta createCuenta() {
        return new Cuenta(
                "478758",
                1L,
                TipoCuenta.AHORROS,
                new BigDecimal("2000.00"),
                true
        );
    }
}