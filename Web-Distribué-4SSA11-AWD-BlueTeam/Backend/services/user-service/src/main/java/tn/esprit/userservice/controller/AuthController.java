package tn.esprit.userservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import tn.esprit.userservice.dto.LoginRequest;
import tn.esprit.userservice.dto.LoginResponse;
import tn.esprit.userservice.service.AuthService;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "Login : renvoie un token JWT")
@SecurityRequirements   // endpoint public : pas de cadenas dans Swagger
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Se connecter : email + mot de passe -> token JWT (valable 1 h)")
    @ApiResponse(responseCode = "200", description = "Token JWT généré")
    @ApiResponse(responseCode = "401", description = "Email ou mot de passe incorrect")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
