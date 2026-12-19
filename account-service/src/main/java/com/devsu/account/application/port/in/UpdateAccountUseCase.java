package com.devsu.account.application.port.in;

import com.devsu.account.application.dto.request.UpdateAccountRequest;
import com.devsu.account.application.dto.response.AccountResponse;

public interface UpdateAccountUseCase {

    AccountResponse update(
            String numeroCuenta,
            UpdateAccountRequest request
    );

}
