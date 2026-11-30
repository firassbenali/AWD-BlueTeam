package tn.esprit.gestiondepayment.caution.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Amount kept from a deposit after a claim")
public record RetenueRequest(

        @Schema(description = "Amount kept; cannot exceed the deposit amount", example = "120.000")
        @NotNull(message = "montantRetenu is required")
        @DecimalMin(value = "0.01", message = "montantRetenu must be greater than 0")
        @Digits(integer = 12, fraction = 3, message = "montantRetenu must have at most 12 integer digits and 3 decimals")
        BigDecimal montantRetenu
) {
}
