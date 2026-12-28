package tn.esprit.gestiondepayment.messaging;

/** Message envoyé par user-service après une inscription. */
public record UtilisateurInscritEvent(
        String eventId,
        int version,
        Long userId,
        String email,
        String nom,
        String prenom,
        String role,
        String occurredAt
) {
}
