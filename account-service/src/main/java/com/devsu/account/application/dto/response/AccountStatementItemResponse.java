package com.devsu.account.application.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record AccountStatementItemResponse(
        String numeroCuenta,
        String tipoCuenta,
        BigDecimal saldoActual,
        List<TransactionResponse> movimientos
) {
}
