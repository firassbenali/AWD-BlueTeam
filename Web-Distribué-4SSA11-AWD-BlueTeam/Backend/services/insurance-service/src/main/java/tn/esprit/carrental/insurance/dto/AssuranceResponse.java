package tn.esprit.carrental.insurance.dto;

import tn.esprit.carrental.insurance.entity.Assurance;
import tn.esprit.carrental.insurance.entity.TypeCouverture;

import java.math.BigDecimal;

/** Réponse renvoyée au client (et au Reservation Service via OpenFeign). */
public record AssuranceResponse(
        Long id,
        String nom,
        TypeCouverture type,
        String description,
        BigDecimal prixParJour,
        BigDecimal franchise,
        BigDecimal plafondCouverture,
        boolean active
) {
    public static AssuranceResponse from(Assurance a) {
        return new AssuranceResponse(
                a.getId(), a.getNom(), a.getType(), a.getDescription(),
                a.getPrixParJour(), a.getFranchise(), a.getPlafondCouverture(), a.isActive());
    }
}
