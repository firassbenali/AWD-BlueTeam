package tn.esprit.reservationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReservationRequest(
        @Schema(description = "Identifiant du client (User Service)", example = "1")
        @NotNull(message = "clientId est obligatoire")
        @Positive(message = "clientId doit être positif")
        Long clientId,

        @Schema(description = "Identifiant du véhicule (Vehicle Service)", example = "1")
        @NotNull(message = "vehicleId est obligatoire")
        @Positive(message = "vehicleId doit être positif")
        Long vehicleId,

        @Schema(description = "Date de début de location", example = "2026-12-10")
        @NotNull(message = "dateDebut est obligatoire")
        LocalDate dateDebut,

        @Schema(description = "Date de fin de location", example = "2026-12-15")
        @NotNull(message = "dateFin est obligatoire")
        LocalDate dateFin,

        @Schema(description = "Identifiant de l'agence de départ", example = "1")
        @NotNull(message = "agenceDepartId est obligatoire")
        @Positive(message = "agenceDepartId doit être positif")
        Long agenceDepartId,

        @Schema(description = "Identifiant de l'agence de retour", example = "1")
        @NotNull(message = "agenceRetourId est obligatoire")
        @Positive(message = "agenceRetourId doit être positif")
        Long agenceRetourId,

        @Schema(description = "Identifiant de la formule d'assurance (optionnel)", example = "1")
        @Positive(message = "assuranceId doit être positif")
        Long assuranceId,

        @Schema(description = "Montant total (calculé automatiquement depuis Vehicle Service si omis)", example = "450.00")
        @Positive(message = "montant doit être positif")
        BigDecimal montant
) {
}
