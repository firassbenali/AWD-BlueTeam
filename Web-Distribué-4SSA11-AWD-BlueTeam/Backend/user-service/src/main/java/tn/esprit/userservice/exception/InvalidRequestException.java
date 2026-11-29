package tn.esprit.userservice.exception;

import java.util.Map;

/** -> 400 Bad Request pour les règles métier (ex. champs obligatoires selon le rôle). */
public class InvalidRequestException extends RuntimeException {

    private final Map<String, String> errors;

    public InvalidRequestException(String message) {
        this(message, Map.of());
    }

    public InvalidRequestException(String message, Map<String, String> errors) {
        super(message);
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
