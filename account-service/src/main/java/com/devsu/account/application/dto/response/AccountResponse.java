package com.devsu.account.application.dto.response;

import com.devsu.account.domain.model.AccountType;

import java.math.BigDecimal;

public record AccountResponse(
        String numeroCuenta,
        Long clienteId,
        AccountType tipo,
        BigDecimal saldoInicial,
        BigDecimal saldoActual,
        boolean estado
) {
}
