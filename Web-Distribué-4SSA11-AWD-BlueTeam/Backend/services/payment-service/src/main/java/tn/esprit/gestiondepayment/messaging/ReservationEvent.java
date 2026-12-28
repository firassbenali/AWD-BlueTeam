package tn.esprit.gestiondepayment.messaging;

import java.math.BigDecimal;

/** Message envoyé par reservation-service. */
public record ReservationEvent(
        String eventType,
        Long reservationId,
        Long clientId,
        Long vehicleId,
        BigDecimal montant,
        String statut
) {
}
