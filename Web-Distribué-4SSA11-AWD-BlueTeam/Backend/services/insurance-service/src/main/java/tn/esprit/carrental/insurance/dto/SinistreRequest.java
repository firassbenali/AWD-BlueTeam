package tn.esprit.carrental.insurance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import tn.esprit.carrental.insurance.entity.TypeSinistre;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Corps de requête pour déclarer / modifier un sinistre. */
public record SinistreRequest(
        @NotNull(message = "reservationId est obligatoire")
        Long reservationId,

        @NotNull(message = "vehiculeId est obligatoire")
        Long vehiculeId,

        @NotNull(message = "clientId est obligatoire")
        Long clientId,

        @NotNull(message = "assuranceId est obligatoire")
        Long assuranceId,

        @NotNull(message = "la date du sinistre est obligatoire")
        @PastOrPresent(message = "la date du sinistre ne peut pas être dans le futur")
        LocalDate dateSinistre,

        @NotNull(message = "le type de sinistre est obligatoire")
        TypeSinistre type,

        @Size(max = 2000)
        String description,

        @NotNull(message = "le montant estimé est obligatoire")
        @DecimalMin(value = "0.0", message = "le montant estimé doit être >= 0")
        BigDecimal montantEstime
) {
}
