package tn.esprit.gestiondepayment.paiement.dto;

import tn.esprit.gestiondepayment.paiement.entity.ModePaiement;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Schema(description = "Data used to update a payment that is still EN_ATTENTE (the reference never changes)")
public record PaiementUpdateRequest(

        @Schema(description = "Id of the reservation being paid", example = "1")
        @NotNull(message = "reservationId is required")
        @Positive(message = "reservationId must be positive")
        Long reservationId,

        @Schema(description = "Amount paid", example = "250.000")
        @NotNull(message = "montant is required")
        @DecimalMin(value = "0.01", message = "montant must be greater than 0")
        @Digits(integer = 12, fraction = 3, message = "montant must have at most 12 integer digits and 3 decimals")
        BigDecimal montant,

        @Schema(description = "Payment method", example = "VIREMENT")
        @NotNull(message = "mode is required")
        ModePaiement mode
) {
}
