package tn.esprit.userservice.dto;

import java.time.LocalDate;

/** Réponse utilisée par Reservation Service (OpenFeign) pour vérifier le permis du client. */
public record PermisValiditeResponse(
        Long clientId,
        String numeroPermis,
        LocalDate dateExpirationPermis,
        LocalDate dateVerifiee,
        boolean valide
) {
}
