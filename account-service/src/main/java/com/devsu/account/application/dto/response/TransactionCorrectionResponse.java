package com.devsu.account.application.dto.response;

public record TransactionCorrectionResponse(
        TransactionResponse original,
        TransactionResponse reversal,
        TransactionResponse correction
) {
}
