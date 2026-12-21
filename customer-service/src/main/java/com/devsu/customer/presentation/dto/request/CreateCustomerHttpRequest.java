package com.devsu.customer.presentation.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record CreateCustomerHttpRequest(

        @NotBlank
        @Size(max = 120)
        String nombre,

        @Size(max = 30)
        String genero,

        @NotNull
        @PositiveOrZero
        Integer edad,

        @NotBlank
        @Size(max = 30)
        String identificacion,

        @Size(max = 200)
        String direccion,

        @Size(max = 30)
        String telefono,

        @NotBlank
        @Size(min = 4, max = 100)
        String password,

        boolean estado

) {
}