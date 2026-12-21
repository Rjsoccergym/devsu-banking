package com.devsu.account.application.port.in;

import com.devsu.account.application.dto.response.TransactionReversalResponse;

public interface ReverseTransactionUseCase {

    TransactionReversalResponse reverse(Long movimientoId);
}
