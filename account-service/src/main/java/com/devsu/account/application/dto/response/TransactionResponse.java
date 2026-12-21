package com.devsu.account.application.dto.response;

import com.devsu.account.domain.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long movimientoId,
        String numeroCuenta,
        LocalDateTime fecha,
        TransactionType tipo,
        BigDecimal valor,
        BigDecimal saldo
) {
}
