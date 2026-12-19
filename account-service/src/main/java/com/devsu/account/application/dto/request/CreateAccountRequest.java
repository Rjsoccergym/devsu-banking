package com.devsu.account.application.dto.request;

import com.devsu.account.domain.model.AccountType;

import java.math.BigDecimal;

public record CreateAccountRequest(
        String numeroCuenta,
        Long clienteId,
        AccountType tipo,
        BigDecimal saldoInicial,
        boolean estado
) {
}
