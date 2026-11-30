package tn.esprit.userservice.event;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Événement métier publié après l'inscription (dossier technique §6.2).
 * Consommateur : Notification Service (e-mail de bienvenue).
 * eventId permet au consommateur d'être idempotent ; version = événement versionné (§6.3).
 */
public record UtilisateurInscritEvent(
        String eventId,
        int version,
        Long userId,
        String email,
        String nom,
        String prenom,
        String role,
        LocalDateTime occurredAt
) {
    public static UtilisateurInscritEvent of(Long userId, String email, String nom, String prenom, String role) {
        return new UtilisateurInscritEvent(UUID.randomUUID().toString(), 1,
                userId, email, nom, prenom, role, LocalDateTime.now());
    }
}
