package com.devsu.customer.application.dto.response;

public record CustomerResponse(
        Long clienteId,
        String nombre,
        String genero,
        Integer edad,
        String identificacion,
        String direccion,
        String telefono,
        boolean estado
) {
}
