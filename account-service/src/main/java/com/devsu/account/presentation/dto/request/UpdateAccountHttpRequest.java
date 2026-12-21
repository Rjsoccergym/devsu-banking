package com.devsu.account.presentation.dto.request;

import com.devsu.account.domain.model.AccountType;
import jakarta.validation.constraints.NotNull;

public record UpdateAccountHttpRequest(

        @NotNull(message = "El tipo de cuenta es obligatorio")
        AccountType tipo,

        boolean estado
) {
}