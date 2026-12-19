package com.devsu.account.domain.exception;

public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(){
        super("Saldo no disponible");
    }

}
