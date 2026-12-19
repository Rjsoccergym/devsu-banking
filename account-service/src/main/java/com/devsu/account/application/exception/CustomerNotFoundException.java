package com.devsu.account.application.exception;

public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(Long clienteId) {
        super("Cliente no encontrado con ID: " + clienteId);

    }
}
