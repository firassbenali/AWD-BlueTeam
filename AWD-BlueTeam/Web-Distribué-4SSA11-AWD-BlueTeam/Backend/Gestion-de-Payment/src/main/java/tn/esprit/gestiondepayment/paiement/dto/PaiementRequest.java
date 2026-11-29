package tn.esprit.gestiondepayment.paiement.dto;

import tn.esprit.gestiondepayment.paiement.entity.ModePaiement;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Data used to create a payment (status starts at EN_ATTENTE)")
public record PaiementRequest(

        @Schema(description = "Payment reference. Optional: generated (PAY-yyyyMMdd-XXXXXX) when omitted",
                example = "PAY-20261129-A1B2C3")
        @Size(max = 50, message = "reference must be at most 50 characters")
        String reference,

        @Schema(description = "Id of the reservation being paid (owned by the Reservation service)", example = "1")
        @NotNull(message = "reservationId is required")
        @Positive(message = "reservationId must be positive")
        Long reservationId,

        @Schema(description = "Amount paid", example = "250.000")
        @NotNull(message = "montant is required")
        @DecimalMin(value = "0.01", message = "montant must be greater than 0")
        @Digits(integer = 12, fraction = 3, message = "montant must have at most 12 integer digits and 3 decimals")
        BigDecimal montant,

        @Schema(description = "Payment method", example = "CARTE")
        @NotNull(message = "mode is required")
        ModePaiement mode
) {
}
