package domain.model;

import lombok.Getter;

import domain.exception.MovimientoInvalidoException;
import domain.exception.SaldoNoDisponibleException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
public class Cuenta {

    private final String numeroCuenta;
    private final Long clienteId;
    private final TipoCuenta tipoCuenta;
    private final BigDecimal saldoInicial;

    private BigDecimal saldoActual;
    private boolean estado;

    public Cuenta(
            String numeroCuenta,
            Long clienteId,
            TipoCuenta tipoCuenta,
            BigDecimal saldoInicial,
            boolean estado
    ) {
        if (numeroCuenta == null || numeroCuenta.isBlank()) {
            throw new IllegalArgumentException(
                    "El número de cuenta es obligatorio"
            );
        }

        if (clienteId == null || clienteId <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del cliente no es válido"
            );
        }

        if (tipoCuenta == null) {
            throw new IllegalArgumentException(
                    "El tipo de cuenta es obligatorio"
            );
        }

        if (saldoInicial == null
                || saldoInicial.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "El saldo inicial no puede ser negativo"
            );
        }

        this.numeroCuenta = numeroCuenta.trim();
        this.clienteId = clienteId;
        this.tipoCuenta = tipoCuenta;
        this.saldoInicial = saldoInicial;
        this.saldoActual = saldoInicial;
        this.estado = estado;
    }

    public Movimiento registrarDeposito(
            BigDecimal valor,
            LocalDateTime fecha
    ) {
        return aplicarMovimiento(
                TipoMovimiento.DEPOSITO,
                valor,
                fecha
        );
    }

    public Movimiento registrarRetiro(
            BigDecimal valor,
            LocalDateTime fecha
    ) {
        return aplicarMovimiento(
                TipoMovimiento.RETIRO,
                valor,
                fecha
        );
    }

    private Movimiento aplicarMovimiento(
            TipoMovimiento tipoMovimiento,
            BigDecimal valor,
            LocalDateTime fecha
    ) {
        if (!estado) {
            throw new MovimientoInvalidoException(
                    "La cuenta se encuentra inactiva"
            );
        }

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new MovimientoInvalidoException(
                    "El valor del movimiento debe ser mayor que cero"
            );
        }

        if (fecha == null) {
            throw new MovimientoInvalidoException(
                    "La fecha del movimiento es obligatoria"
            );
        }

        BigDecimal nuevoSaldo;

        if (tipoMovimiento == TipoMovimiento.DEPOSITO) {
            nuevoSaldo = saldoActual.add(valor);
        } else {
            if (saldoActual.compareTo(valor) < 0) {
                throw new SaldoNoDisponibleException();
            }

            nuevoSaldo = saldoActual.subtract(valor);
        }

        Movimiento movimiento = new Movimiento(
                null,
                fecha,
                tipoMovimiento,
                valor,
                nuevoSaldo
        );

        this.saldoActual = nuevoSaldo;

        return movimiento;
    }

    public void activar() {
        this.estado = true;
    }

    public void desactivar() {
        this.estado = false;
    }

}
