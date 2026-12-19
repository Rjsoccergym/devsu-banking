package com.devsu.account.application.port.in;

import com.devsu.account.application.dto.response.AccountResponse;

public interface GetAccountUseCase {

    AccountResponse getByNumber(String numeroCuenta);

}
