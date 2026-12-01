package tn.esprit.gestiondepayment.common.exception;

/** A business rule prevents the operation (wrong status, duplicate, ...) -> HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
