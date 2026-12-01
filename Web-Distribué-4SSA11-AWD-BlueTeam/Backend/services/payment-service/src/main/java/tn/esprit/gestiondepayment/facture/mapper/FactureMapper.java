package tn.esprit.gestiondepayment.facture.mapper;

import tn.esprit.gestiondepayment.facture.dto.FactureRequest;
import tn.esprit.gestiondepayment.facture.dto.FactureResponse;
import tn.esprit.gestiondepayment.facture.entity.Facture;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Converts between entities and DTOs and computes the invoice amounts. */
public final class FactureMapper {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private FactureMapper() {
    }

    /** Copies the request onto the invoice and recomputes montantTVA and montantTTC. */
    public static void updateEntity(Facture facture, FactureRequest request) {
        BigDecimal ht = request.montantHT().setScale(3, RoundingMode.HALF_UP);
        BigDecimal taux = request.tauxTVA().setScale(2, RoundingMode.HALF_UP);
        BigDecimal tva = ht.multiply(taux).divide(HUNDRED, 3, RoundingMode.HALF_UP);

        facture.setReservationId(request.reservationId());
        facture.setMontantHT(ht);
        facture.setTauxTVA(taux);
        facture.setMontantTVA(tva);
        facture.setMontantTTC(ht.add(tva));
    }

    public static FactureResponse toResponse(Facture facture) {
        return new FactureResponse(facture.getId(), facture.getNumero(), facture.getReservationId(),
                facture.getMontantHT(), facture.getTauxTVA(), facture.getMontantTVA(), facture.getMontantTTC(),
                facture.getStatut(), facture.getDateEmission());
    }
}
