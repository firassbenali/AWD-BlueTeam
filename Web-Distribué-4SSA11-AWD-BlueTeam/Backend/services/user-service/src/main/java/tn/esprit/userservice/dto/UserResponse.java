package tn.esprit.userservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import tn.esprit.userservice.entity.Role;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Profil renvoyé par l'API. Les champs Client / Agent n'apparaissent que s'ils sont remplis. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UserResponse(
        Long id,
        String email,
        String nom,
        String prenom,
        String telephone,
        Role role,
        LocalDateTime createdAt,
        AdresseDto adresse,
        // Client
        String numeroPermis,
        LocalDate dateExpirationPermis,
        String numeroCIN,
        // Agent
        Long agenceId,
        String matricule
) {
}
