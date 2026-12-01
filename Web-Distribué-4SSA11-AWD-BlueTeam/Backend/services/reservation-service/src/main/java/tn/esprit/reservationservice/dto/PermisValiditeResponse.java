package tn.esprit.reservationservice.dto;

import java.time.LocalDate;

/** DTO miroir de User Service (OpenFeign) pour vérifier le permis du client. */
public record PermisValiditeResponse(
        Long clientId,
        String numeroPermis,
        LocalDate dateExpirationPermis,
        LocalDate dateVerifiee,
        boolean valide
) {
}
