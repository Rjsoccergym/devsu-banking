package com.devsu.account.application.dto.request;

import com.devsu.account.domain.model.AccountType;

public record UpdateAccountRequest(
        AccountType tipo,
        boolean estado
) {
}
