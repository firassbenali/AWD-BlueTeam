package tn.esprit.carrental.insurance.dto;

import tn.esprit.carrental.insurance.entity.Sinistre;
import tn.esprit.carrental.insurance.entity.StatutSinistre;
import tn.esprit.carrental.insurance.entity.TypeSinistre;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record SinistreResponse(
        Long id,
        Long reservationId,
        Long vehiculeId,
        Long clientId,
        Long assuranceId,
        String assuranceNom,
        LocalDate dateSinistre,
        TypeSinistre type,
        String description,
        BigDecimal montantEstime,
        BigDecimal montantACharge,
        StatutSinistre statut,
        LocalDateTime dateDeclaration
) {
    public static SinistreResponse from(Sinistre s) {
        return new SinistreResponse(
                s.getId(), s.getReservationId(), s.getVehiculeId(), s.getClientId(),
                s.getAssurance().getId(), s.getAssurance().getNom(),
                s.getDateSinistre(), s.getType(), s.getDescription(),
                s.getMontantEstime(), s.getMontantACharge(), s.getStatut(), s.getDateDeclaration());
    }
}
