package tn.esprit.reservationservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RentalContractReturnRequest(
        @Schema(description = "Kilométrage au retour", example = "45650")
        @NotNull(message = "kilometrageRetour est obligatoire")
        @Min(value = 0, message = "kilometrageRetour doit être >= 0")
        Integer kilometrageRetour,

        @Schema(description = "État du véhicule au retour", example = "Bon état, plein effectué")
        @NotBlank(message = "etatRetour est obligatoire")
        String etatRetour
) {
}
