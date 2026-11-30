package tn.esprit.reservationservice.dto;

import tn.esprit.reservationservice.entity.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long clientId,
        Long vehicleId,
        LocalDate dateDebut,
        LocalDate dateFin,
        Long agenceDepartId,
        Long agenceRetourId,
        BigDecimal montant,
        ReservationStatus statut,
        Long assuranceId,
        boolean paye,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
