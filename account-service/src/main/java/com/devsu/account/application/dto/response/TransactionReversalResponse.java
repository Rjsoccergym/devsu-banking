package com.devsu.account.application.dto.response;

public record TransactionReversalResponse(
        TransactionResponse original,
        TransactionResponse reversal
) {
}
