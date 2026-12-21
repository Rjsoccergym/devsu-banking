package com.devsu.account.application.exception;

public class TransactionNotFoundException extends RuntimeException {

    public TransactionNotFoundException(Long movimientoId) {
        super("Movimiento no encontrado: " + movimientoId);
    }

}
