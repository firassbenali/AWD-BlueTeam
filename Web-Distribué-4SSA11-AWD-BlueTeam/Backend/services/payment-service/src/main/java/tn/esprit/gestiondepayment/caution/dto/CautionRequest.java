package tn.esprit.gestiondepayment.caution.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Data used to create or update a security deposit (status starts at BLOQUEE)")
public record CautionRequest(

        @Schema(description = "Id of the reservation covered by the deposit (owned by the Reservation service)", example = "1")
        @NotNull(message = "reservationId is required")
        @Positive(message = "reservationId must be positive")
        Long reservationId,

        @Schema(description = "Deposit amount", example = "500.000")
        @NotNull(message = "montant is required")
        @DecimalMin(value = "0.01", message = "montant must be greater than 0")
        @Digits(integer = 12, fraction = 3, message = "montant must have at most 12 integer digits and 3 decimals")
        BigDecimal montant
) {
}
