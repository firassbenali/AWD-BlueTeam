package tn.esprit.gestiondepayment.paiement.mapper;

import tn.esprit.gestiondepayment.paiement.dto.PaiementRequest;
import tn.esprit.gestiondepayment.paiement.dto.PaiementResponse;
import tn.esprit.gestiondepayment.paiement.dto.PaiementUpdateRequest;
import tn.esprit.gestiondepayment.paiement.entity.Paiement;

import java.math.RoundingMode;

/** Converts between entities and DTOs. */
public final class PaiementMapper {

    private PaiementMapper() {
    }

    /** Status and date are set by the service. */
    public static Paiement toEntity(PaiementRequest request, String reference) {
        Paiement paiement = new Paiement();
        paiement.setReference(reference);
        paiement.setReservationId(request.reservationId());
        paiement.setMontant(request.montant().setScale(3, RoundingMode.HALF_UP));
        paiement.setMode(request.mode());
        return paiement;
    }

    public static void updateEntity(Paiement paiement, PaiementUpdateRequest request) {
        paiement.setReservationId(request.reservationId());
        paiement.setMontant(request.montant().setScale(3, RoundingMode.HALF_UP));
        paiement.setMode(request.mode());
    }

    public static PaiementResponse toResponse(Paiement paiement) {
        return new PaiementResponse(paiement.getId(), paiement.getReference(), paiement.getReservationId(),
                paiement.getMontant(), paiement.getMode(), paiement.getStatut(), paiement.getDatePaiement());
    }
}
