package com.devsu.account.application.port.in;

import com.devsu.account.application.dto.request.CreateAccountRequest;
import com.devsu.account.application.dto.response.AccountResponse;

public interface CreateAccountUseCase {

    AccountResponse create(CreateAccountRequest request);

}
