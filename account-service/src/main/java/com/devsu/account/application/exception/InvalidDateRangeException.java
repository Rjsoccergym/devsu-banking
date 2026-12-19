package com.devsu.account.application.exception;

public class InvalidDateRangeException extends RuntimeException {

    public InvalidDateRangeException() {
        super("El rango de fechas proporcionado no es válido");

    }
}
