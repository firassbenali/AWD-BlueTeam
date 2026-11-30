package tn.esprit.gestiondepayment.caution.mapper;

import tn.esprit.gestiondepayment.caution.dto.CautionRequest;
import tn.esprit.gestiondepayment.caution.dto.CautionResponse;
import tn.esprit.gestiondepayment.caution.entity.Caution;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Converts between entities and DTOs. */
public final class CautionMapper {

    private CautionMapper() {
    }

    /** Status and dates are set by the service. */
    public static void updateEntity(Caution caution, CautionRequest request) {
        caution.setReservationId(request.reservationId());
        caution.setMontant(request.montant().setScale(3, RoundingMode.HALF_UP));
    }

    public static CautionResponse toResponse(Caution caution) {
        BigDecimal retenu = caution.getMontantRetenu() != null
                ? caution.getMontantRetenu()
                : BigDecimal.ZERO.setScale(3);
        return new CautionResponse(caution.getId(), caution.getReservationId(), caution.getMontant(), retenu,
                caution.getStatut(), caution.getDateBlocage(), caution.getDateRestitution());
    }
}
