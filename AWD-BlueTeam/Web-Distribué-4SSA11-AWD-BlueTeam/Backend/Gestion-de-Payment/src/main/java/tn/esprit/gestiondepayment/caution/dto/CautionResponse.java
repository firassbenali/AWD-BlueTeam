package tn.esprit.gestiondepayment.caution.dto;

import tn.esprit.gestiondepayment.caution.entity.StatutCaution;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Security deposit returned by the API")
public record CautionResponse(

        @Schema(example = "6741f0c2a1b2c3d4e5f6071a")
        String id,

        @Schema(example = "1")
        Long reservationId,

        @Schema(example = "500.000")
        BigDecimal montant,

        @Schema(example = "0.000")
        BigDecimal montantRetenu,

        @Schema(example = "BLOQUEE")
        StatutCaution statut,

        @Schema(example = "2026-11-29T18:30:00", type = "string", format = "date-time")
        LocalDateTime dateBlocage,

        @Schema(example = "2026-12-05T10:00:00", type = "string", format = "date-time", nullable = true)
        LocalDateTime dateRestitution
) {
}
