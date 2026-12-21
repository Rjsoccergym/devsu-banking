package com.devsu.account.application.dto.request;

import com.devsu.account.domain.model.TransactionType;

import java.math.BigDecimal;

public record RegisterTransactionRequest(
        TransactionType tipo,
        BigDecimal valor
) {
}
