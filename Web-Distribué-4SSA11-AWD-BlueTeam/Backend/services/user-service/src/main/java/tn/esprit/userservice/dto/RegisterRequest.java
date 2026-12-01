package tn.esprit.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import tn.esprit.userservice.entity.Role;

import java.time.LocalDate;

/**
 * Corps de POST /api/users/register.
 * Champs communs obligatoires + champs propres au rôle :
 *  - CLIENT : numeroPermis, dateExpirationPermis, numeroCIN
 *  - AGENT  : agenceId, matricule
 * Si role est absent, l'utilisateur est inscrit comme CLIENT.
 */
public record RegisterRequest(
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 6, max = 72, message = "Le mot de passe doit contenir entre 6 et 72 caractères")
        @Schema(example = "secret123")
        String password,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 50)
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 50)
        String prenom,

        @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "Numéro de téléphone invalide (8 à 15 chiffres)")
        String telephone,

        @Schema(description = "CLIENT par défaut", example = "CLIENT")
        Role role,

        @Valid
        AdresseDto adresse,

        // ---- Client ----
        String numeroPermis,

        @Schema(example = "2030-05-31")
        LocalDate dateExpirationPermis,

        @Pattern(regexp = "^[0-9]{8}$", message = "Le numéro CIN doit contenir 8 chiffres")
        String numeroCIN,

        // ---- Agent ----
        Long agenceId,
        String matricule
) {
}
