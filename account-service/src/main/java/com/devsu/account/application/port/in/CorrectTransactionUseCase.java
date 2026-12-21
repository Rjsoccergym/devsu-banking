package com.devsu.account.application.port.in;

import com.devsu.account.application.dto.request.RegisterTransactionRequest;
import com.devsu.account.application.dto.response.TransactionCorrectionResponse;

public interface CorrectTransactionUseCase {

    TransactionCorrectionResponse correct(
            Long movimientoId,
            RegisterTransactionRequest request
    );
}
