package com.devsu.account.presentation.dto.request;

import com.devsu.account.domain.model.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RegisterTransactionHttpRequest(

        @NotNull(message = "El tipo de transacción es obligatorio")
        TransactionType tipo,

        @NotNull(message = "El valor de la transacción es obligatorio")
        @DecimalMin(
                value = "0.01",
                message = "El valor de la transacción debe ser mayor que cero"
        )
        BigDecimal valor
) {
}