package tn.esprit.carrental.insurance.exception;

import java.time.LocalDateTime;
import java.util.List;

/** Format JSON commun des erreurs renvoyées par le service. */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details
) {
}
