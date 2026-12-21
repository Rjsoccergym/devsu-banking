package com.devsu.account.application.exception;

public class TransactionAlreadyProcessedException extends RuntimeException {

    public TransactionAlreadyProcessedException(Long movimientoId) {
        super("El movimiento ya fue revertido o corregido: " + movimientoId);
    }

}
