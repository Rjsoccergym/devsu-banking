package com.devsu.customer.application.exception;

public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(Long clienteId) {
        super("Cliente no encontrado con ID: " + clienteId);
    }

}
