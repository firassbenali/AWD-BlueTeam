package tn.esprit.carrental.insurance.exception;

/** -> 409 Conflict (doublon, transition de statut interdite...) */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
