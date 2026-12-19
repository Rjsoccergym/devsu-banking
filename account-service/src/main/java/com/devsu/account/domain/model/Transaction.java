package com.devsu.account.domain.model;

import lombok.Getter;

import com.devsu.account.domain.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
public class Transaction {

    private final Long id;
    private final LocalDateTime fecha;
    private final TransactionType tipo;
    private final BigDecimal valor;
    private final BigDecimal saldo;

    public Transaction(
            Long id,
            LocalDateTime fecha,
            TransactionType tipo,
            BigDecimal valor,
            BigDecimal saldo
    ) {
        if (fecha == null) {
            throw new InvalidTransactionException(
                    "La fecha del movimiento es obligatoria"
            );
        }

        if (tipo == null) {
            throw new InvalidTransactionException(
                    "El tipo de movimiento es obligatorio"
            );
        }

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException(
                    "El valor del movimiento debe ser mayor que cero"
            );
        }

        if (saldo == null || saldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidTransactionException(
                    "El saldo del movimiento no puede ser negativo"
            );
        }

        this.id = id;
        this.fecha = fecha;
        this.tipo = tipo;
        this.valor = valor;
        this.saldo = saldo;
    }

}