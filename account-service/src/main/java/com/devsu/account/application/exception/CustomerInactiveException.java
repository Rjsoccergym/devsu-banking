package com.devsu.account.application.exception;

public class CustomerInactiveException extends RuntimeException {

    public CustomerInactiveException(Long clienteId) {
        super("El cliente se encuentra inactivo: " + clienteId);

    }
}
