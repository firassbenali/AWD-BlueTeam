package tn.esprit.reservationservice.dto;

import java.time.LocalDateTime;

public record RentalContractResponse(
        Long id,
        Long reservationId,
        String terms,
        LocalDateTime signedAt,
        Integer kilometrageDepart,
        String etatDepart,
        Integer kilometrageRetour,
        String etatRetour,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
