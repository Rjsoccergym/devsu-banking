package com.devsu.customer.application.dto.request;

public record CreateCustomerRequest(
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        String password,
        boolean estado
) {
}
