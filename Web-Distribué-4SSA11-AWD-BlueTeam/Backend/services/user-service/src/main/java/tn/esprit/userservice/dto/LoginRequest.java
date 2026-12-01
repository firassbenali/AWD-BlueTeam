package tn.esprit.userservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Corps de POST /api/auth/login */
public record LoginRequest(
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        @Schema(example = "client@test.tn")
        String email,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Schema(example = "secret123")
        String password
) {
}
