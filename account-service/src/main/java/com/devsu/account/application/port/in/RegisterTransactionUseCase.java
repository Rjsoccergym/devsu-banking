package com.devsu.account.application.port.in;

import com.devsu.account.application.dto.request.RegisterTransactionRequest;
import com.devsu.account.application.dto.response.TransactionResponse;

public interface RegisterTransactionUseCase {

    TransactionResponse register(
            String numeroCuenta,
            RegisterTransactionRequest request
    );

}
