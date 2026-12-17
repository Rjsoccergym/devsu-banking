package application.exception;

public class DuplicateIdentificationException extends RuntimeException {

    public DuplicateIdentificationException(String identificacion) {
        super("Ya existe un cliente con identificación: " + identificacion);
    }

}
