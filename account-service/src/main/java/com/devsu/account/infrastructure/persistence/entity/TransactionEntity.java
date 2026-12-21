package com.devsu.account.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "movimientos")
@NoArgsConstructor
public class TransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "movimiento_id")
    private Long movimientoId;

    @Column(name = "numero_cuenta", nullable = false, length = 30)
    private String numeroCuenta;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private TransactionTypeEnum tipoMovimiento;

    @Column(name = "valor", nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(name = "saldo", nullable = false, precision = 15, scale = 2)
    private BigDecimal saldo;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_registro", nullable = false, length = 20)
    private TransactionRecordTypeEnum tipoRegistro;

    @Column(name = "movimiento_referencia_id")
    private Long movimientoReferenciaId;

    public TransactionEntity(
            String numeroCuenta,
            LocalDateTime fecha,
            TransactionTypeEnum tipoMovimiento,
            BigDecimal valor,
            BigDecimal saldo
    ) {
        this(
                numeroCuenta,
                fecha,
                tipoMovimiento,
                valor,
                saldo,
                TransactionRecordTypeEnum.ORIGINAL,
                null
        );
    }

    public TransactionEntity(
            String numeroCuenta,
            LocalDateTime fecha,
            TransactionTypeEnum tipoMovimiento,
            BigDecimal valor,
            BigDecimal saldo,
            TransactionRecordTypeEnum tipoRegistro,
            Long movimientoReferenciaId
    ) {
        this.numeroCuenta = numeroCuenta;
        this.fecha = fecha;
        this.tipoMovimiento = tipoMovimiento;
        this.valor = valor;
        this.saldo = saldo;
        this.tipoRegistro = tipoRegistro;
        this.movimientoReferenciaId = movimientoReferenciaId;
    }
}