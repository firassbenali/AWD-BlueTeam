package tn.esprit.gestiondepayment.paiement.dto;

import tn.esprit.gestiondepayment.paiement.entity.ModePaiement;
import tn.esprit.gestiondepayment.paiement.entity.StatutPaiement;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Payment returned by the API")
public record PaiementResponse(

        @Schema(example = "6741f0c2a1b2c3d4e5f60718")
        String id,

        @Schema(example = "PAY-20261129-A1B2C3")
        String reference,

        @Schema(example = "1")
        Long reservationId,

        @Schema(example = "250.000")
        BigDecimal montant,

        @Schema(example = "CARTE")
        ModePaiement mode,

        @Schema(example = "EN_ATTENTE")
        StatutPaiement statut,

        @Schema(example = "2026-11-29T18:30:00", type = "string", format = "date-time")
        LocalDateTime datePaiement
) {
}
