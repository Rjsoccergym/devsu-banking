package com.devsu.account.domain.model;

import lombok.Getter;

import com.devsu.account.domain.exception.InvalidTransactionException;
import com.devsu.account.domain.exception.InsufficientFundsException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
public class Account {

    private final String numeroCuenta;
    private final Long clienteId;
    private final BigDecimal saldoInicial;

    private BigDecimal saldoActual;
    private AccountType tipoCuenta;
    private boolean estado;

    public Account(
            String numeroCuenta,
            Long clienteId,
            AccountType tipoCuenta,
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

    public void actualizarTipo(AccountType accountType) {
        if (accountType == null) {
            throw new IllegalArgumentException(
                    "El tipo de cuenta es obligatorio"
            );
        }

        this.tipoCuenta = accountType;
    }

    public Transaction registrarDeposito(
            BigDecimal valor,
            LocalDateTime fecha
    ) {
        return aplicarMovimiento(
                TransactionType.DEPOSITO,
                valor,
                fecha,
                TransactionRecordType.ORIGINAL,
                null
        );
    }

    public Transaction registrarRetiro(
            BigDecimal valor,
            LocalDateTime fecha
    ) {
        return aplicarMovimiento(
                TransactionType.RETIRO,
                valor,
                fecha,
                TransactionRecordType.ORIGINAL,
                null
        );
    }

    public Transaction registrarReversa(
            TransactionType tipo,
            BigDecimal valor,
            LocalDateTime fecha,
            Long movimientoReferenciaId
    ) {
        return aplicarMovimiento(
                tipo,
                valor,
                fecha,
                TransactionRecordType.REVERSA,
                movimientoReferenciaId
        );
    }

    public Transaction registrarCorreccion(
            TransactionType tipo,
            BigDecimal valor,
            LocalDateTime fecha,
            Long movimientoReferenciaId
    ) {
        return aplicarMovimiento(
                tipo,
                valor,
                fecha,
                TransactionRecordType.CORRECCION,
                movimientoReferenciaId
        );
    }

    private Transaction aplicarMovimiento(
            TransactionType transactionType,
            BigDecimal valor,
            LocalDateTime fecha,
            TransactionRecordType tipoRegistro,
            Long movimientoReferenciaId
    ) {
        if (!estado) {
            throw new InvalidTransactionException(
                    "La cuenta se encuentra inactiva"
            );
        }

        if (transactionType == null) {
            throw new InvalidTransactionException(
                    "El tipo de movimiento es obligatorio"
            );
        }

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException(
                    "El valor del movimiento debe ser mayor que cero"
            );
        }

        if (fecha == null) {
            throw new InvalidTransactionException(
                    "La fecha del movimiento es obligatoria"
            );
        }

        BigDecimal nuevoSaldo;

        if (transactionType == TransactionType.DEPOSITO) {
            nuevoSaldo = saldoActual.add(valor);
        } else {
            if (saldoActual.compareTo(valor) < 0) {
                throw new InsufficientFundsException();
            }

            nuevoSaldo = saldoActual.subtract(valor);
        }

        Transaction transaction = new Transaction(
                null,
                fecha,
                transactionType,
                valor,
                nuevoSaldo,
                tipoRegistro,
                movimientoReferenciaId
        );

        this.saldoActual = nuevoSaldo;

        return transaction;
    }

    public void restaurarSaldo(BigDecimal saldoActual) {
        if (saldoActual == null
                || saldoActual.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "El saldo actual no puede ser negativo"
            );
        }

        this.saldoActual = saldoActual;
    }

    public void activar() {
        this.estado = true;
    }

    public void desactivar() {
        this.estado = false;
    }
}
