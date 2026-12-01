package tn.esprit.userservice.exception;

/** -> 409 Conflict (email, CIN, numéro de permis ou matricule déjà utilisé) */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
