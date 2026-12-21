package com.devsu.account.application.port.in;

import com.devsu.account.application.dto.response.TransactionResponse;

import java.util.List;

public interface GetAccountTransactionsUseCase {

    List<TransactionResponse> getByAccount(String numeroCuenta);

}
