package tn.esprit.carrental.insurance.dto;

import java.math.BigDecimal;

/**
 * Prix de l'assurance pour une location de nbJours jours.
 * Utilisable par le Reservation Service (OpenFeign) pour calculer le total d'une réservation.
 */
public record PrixAssuranceResponse(
        Long assuranceId,
        String nom,
        BigDecimal prixParJour,
        int nbJours,
        BigDecimal prixTotal,
        BigDecimal franchise
) {
}
