package tn.esprit.carrental.insurance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.carrental.insurance.entity.TypeCouverture;

import java.math.BigDecimal;

/** Corps de requête pour créer / modifier une formule d'assurance. */
public record AssuranceRequest(
        @NotBlank(message = "le nom est obligatoire")
        @Size(max = 100)
        String nom,

        @NotNull(message = "le type de couverture est obligatoire")
        TypeCouverture type,

        @Size(max = 1000)
        String description,

        @NotNull(message = "le prix par jour est obligatoire")
        @DecimalMin(value = "0.0", inclusive = false, message = "le prix par jour doit être > 0")
        BigDecimal prixParJour,

        @NotNull(message = "la franchise est obligatoire")
        @DecimalMin(value = "0.0", message = "la franchise doit être >= 0")
        BigDecimal franchise,

        @NotNull(message = "le plafond de couverture est obligatoire")
        @DecimalMin(value = "0.0", inclusive = false, message = "le plafond doit être > 0")
        BigDecimal plafondCouverture
) {
}
