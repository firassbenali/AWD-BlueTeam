package tn.esprit.userservice.dto;

import tn.esprit.userservice.entity.Role;

/** Réponse du login : le token à envoyer ensuite dans l'en-tête "Authorization: Bearer <token>". */
public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn,
        Long userId,
        String email,
        Role role
) {
}
