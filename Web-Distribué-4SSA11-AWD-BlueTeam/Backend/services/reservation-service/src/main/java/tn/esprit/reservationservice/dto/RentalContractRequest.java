package tn.esprit.reservationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record RentalContractRequest(
        @Schema(description = "Identifiant de la réservation associée", example = "1")
        @NotNull(message = "reservationId est obligatoire")
        @Positive(message = "reservationId doit être positif")
        Long reservationId,

        @Schema(description = "Conditions générales du contrat", example = "Location standard avec plein d'essence")
        String terms,

        @Schema(description = "Date/heure de signature (par défaut maintenant)")
        LocalDateTime signedAt,

        @Schema(description = "Kilométrage au départ", example = "45200")
        @NotNull(message = "kilometrageDepart est obligatoire")
        @Min(value = 0, message = "kilometrageDepart doit être >= 0")
        Integer kilometrageDepart,

        @Schema(description = "État du véhicule au départ", example = "Bon état, aucune rayure")
        @NotBlank(message = "etatDepart est obligatoire")
        String etatDepart
) {
}
