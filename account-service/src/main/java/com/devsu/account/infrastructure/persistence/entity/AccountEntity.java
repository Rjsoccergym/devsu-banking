package com.devsu.account.infrastructure.persistence.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Getter
@Entity
@Table(name = "cuentas")
@NoArgsConstructor
public class AccountEntity {

    @Id
    @Column(name = "numero_cuenta", nullable = false, length = 30)
    private String numeroCuenta;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private AccountTypeEnum tipoCuenta;

    @Column(name = "saldo_inicial", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoInicial;

    @Column(name = "saldo_actual", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldoActual;

    @Column(name = "estado", nullable = false)
    private boolean estado;

    public AccountEntity(
            String numeroCuenta,
            Long clienteId,
            AccountTypeEnum tipoCuenta,
            BigDecimal saldoInicial,
            BigDecimal saldoActual,
            boolean estado
    ) {
        this.numeroCuenta = numeroCuenta;
        this.clienteId = clienteId;
        this.tipoCuenta = tipoCuenta;
        this.saldoInicial = saldoInicial;
        this.saldoActual = saldoActual;
        this.estado = estado;
    }

    public void actualizarSaldo(BigDecimal nuevoSaldo) {
        if (nuevoSaldo == null || nuevoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "El saldo actual no puede ser negativo"
            );
        }

        this.saldoActual = nuevoSaldo;
    }

}