package tn.esprit.gestiondepayment.common.exception;

/** The request is well formed but its values break a business rule -> HTTP 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
