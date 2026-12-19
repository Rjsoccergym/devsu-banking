package com.devsu.customer.application.dto.request;

public record UpdateCustomerRequest(
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        boolean estado
) {
}
