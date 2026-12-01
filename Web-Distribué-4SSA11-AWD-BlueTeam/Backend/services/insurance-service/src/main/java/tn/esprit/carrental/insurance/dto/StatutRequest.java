package tn.esprit.carrental.insurance.dto;

import jakarta.validation.constraints.NotNull;
import tn.esprit.carrental.insurance.entity.StatutSinistre;

/** Corps de PATCH /api/claims/{id}/status */
public record StatutRequest(
        @NotNull(message = "le statut est obligatoire")
        StatutSinistre statut
) {
}
