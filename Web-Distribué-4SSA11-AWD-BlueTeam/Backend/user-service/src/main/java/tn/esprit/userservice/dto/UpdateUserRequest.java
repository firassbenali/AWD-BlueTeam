package tn.esprit.userservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * Corps de PUT /api/users/{id}.
 * L'email et le rôle ne sont pas modifiables ici (l'email est l'identité dans Keycloak).
 * adresse = null  => l'adresse est supprimée (PUT remplace la ressource).
 * Champs Client / Agent : pris en compte seulement s'ils sont fournis et correspondent au rôle.
 */
public record UpdateUserRequest(
        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 50)
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 50)
        String prenom,

        @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "Numéro de téléphone invalide (8 à 15 chiffres)")
        String telephone,

        @Valid
        AdresseDto adresse,

        // ---- Client ----
        String numeroPermis,
        LocalDate dateExpirationPermis,
        @Pattern(regexp = "^[0-9]{8}$", message = "Le numéro CIN doit contenir 8 chiffres")
        String numeroCIN,

        // ---- Agent ----
        Long agenceId,
        String matricule
) {
}
