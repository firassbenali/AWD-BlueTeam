package tn.esprit.gestiondepayment.facture.dto;

import tn.esprit.gestiondepayment.facture.entity.StatutFacture;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Invoice returned by the API")
public record FactureResponse(

        @Schema(example = "6741f0c2a1b2c3d4e5f60719")
        String id,

        @Schema(example = "FAC-2026-A1B2C3")
        String numero,

        @Schema(example = "1")
        Long reservationId,

        @Schema(example = "210.084")
        BigDecimal montantHT,

        @Schema(example = "19.00")
        BigDecimal tauxTVA,

        @Schema(example = "39.916")
        BigDecimal montantTVA,

        @Schema(example = "250.000")
        BigDecimal montantTTC,

        @Schema(example = "EMISE")
        StatutFacture statut,

        @Schema(example = "2026-11-29", type = "string", format = "date")
        LocalDate dateEmission
) {
}
