package com.devsu.account.application.exception;

public class DuplicateAccountException extends RuntimeException {

    public DuplicateAccountException(String numeroCuenta) {
        super("Ya existe una cuenta con número: " + numeroCuenta);

    }
}
