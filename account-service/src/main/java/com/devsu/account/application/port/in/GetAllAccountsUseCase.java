package com.devsu.account.application.port.in;

import com.devsu.account.application.dto.response.AccountResponse;

import java.util.List;

public interface GetAllAccountsUseCase {

    List<AccountResponse> getAll();

}
