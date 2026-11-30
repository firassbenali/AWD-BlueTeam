package tn.esprit.gestiondepayment.facture.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Data used to create or update an invoice. VAT and total (TTC) are computed by the API")
public record FactureRequest(

        @Schema(description = "Id of the reservation invoiced (owned by the Reservation service)", example = "1")
        @NotNull(message = "reservationId is required")
        @Positive(message = "reservationId must be positive")
        Long reservationId,

        @Schema(description = "Amount excluding VAT", example = "210.084")
        @NotNull(message = "montantHT is required")
        @DecimalMin(value = "0.01", message = "montantHT must be greater than 0")
        @Digits(integer = 12, fraction = 3, message = "montantHT must have at most 12 integer digits and 3 decimals")
        BigDecimal montantHT,

        @Schema(description = "VAT rate in percent", example = "19")
        @NotNull(message = "tauxTVA is required")
        @DecimalMin(value = "0", message = "tauxTVA must be between 0 and 100")
        @DecimalMax(value = "100", message = "tauxTVA must be between 0 and 100")
        @Digits(integer = 3, fraction = 2, message = "tauxTVA must have at most 2 decimals")
        BigDecimal tauxTVA,

        @Schema(description = "Issue date (yyyy-MM-dd). Optional: today by default", example = "2026-11-29",
                type = "string", format = "date")
        @PastOrPresent(message = "dateEmission cannot be in the future")
        LocalDate dateEmission
) {
}
