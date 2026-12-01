package tn.esprit.userservice.exception;

/** Email inconnu ou mot de passe incorrect -> 401 (message volontairement identique dans les deux cas). */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Email ou mot de passe incorrect.");
    }
}
