package tn.esprit.userservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.userservice.dto.PermisValiditeResponse;
import tn.esprit.userservice.dto.RegisterRequest;
import tn.esprit.userservice.dto.UpdateUserRequest;
import tn.esprit.userservice.dto.UserResponse;
import tn.esprit.userservice.entity.Role;
import tn.esprit.userservice.service.IUserService;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

/**
 * Contrat d'API du User Service (dossier technique §7.1).
 * La connexion (login) est gérée par Keycloak : aucun endpoint de login ici.
 * Les codes 401/403 sont produits par la Gateway (vérification du JWT + RBAC).
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "User", description = "Comptes, rôles et profils (Client, Agent, Admin)")
public class UserController {

    private final IUserService userService;

    public UserController(IUserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Inscription d'un utilisateur (CLIENT par défaut)")
    @ApiResponse(responseCode = "201", description = "Utilisateur créé (en-tête Location)")
    @ApiResponse(responseCode = "400", description = "Requête invalide")
    @ApiResponse(responseCode = "409", description = "Email, CIN, permis ou matricule déjà utilisé")
    @io.swagger.v3.oas.annotations.security.SecurityRequirements   // public : pas besoin de token pour s'inscrire
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse created = userService.register(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/users/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    /**
     * Profil de l'utilisateur connecte (utilise par le Frontend).
     * Mode keycloak : email lu dans le token Keycloak verifie par ce service.
     * Mode jwt : email transmis par la Gateway dans l'en-tete X-User-Email.
     */
    @Operation(summary = "Mon profil : l'utilisateur du token")
    @ApiResponse(responseCode = "200", description = "Profil trouvé")
    @ApiResponse(responseCode = "404", description = "Aucun profil pour cet email : compléter l'inscription")
    @GetMapping("/me")
    public UserResponse me(@RequestHeader(value = "X-User-Email", required = false) String headerEmail,
                           Authentication authentication) {
        String email = headerEmail;
        if (authentication instanceof JwtAuthenticationToken jwt) {
            email = jwt.getToken().getClaimAsString("email");
        }
        if (email == null || email.isBlank()) {
            throw new tn.esprit.userservice.exception.InvalidRequestException("Utilisateur non identifié : token sans email.");
        }
        return userService.getByEmail(email);
    }

    @Operation(summary = "Consulter un profil")
    @ApiResponse(responseCode = "200", description = "Profil trouvé")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @Operation(summary = "Modifier un profil (email et rôle non modifiables)")
    @ApiResponse(responseCode = "200", description = "Profil modifié")
    @ApiResponse(responseCode = "400", description = "Requête invalide")
    @ApiResponse(responseCode = "403", description = "Accès refusé (contrôlé par la Gateway)")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    @ApiResponse(responseCode = "409", description = "CIN, permis ou matricule déjà utilisé")
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return userService.update(id, request);
    }

    // ---------- Endpoints complémentaires (administration et appels inter-services) ----------

    @Operation(summary = "Lister les utilisateurs (ADMIN), filtre optionnel par rôle")
    @ApiResponse(responseCode = "200", description = "Liste des utilisateurs")
    @GetMapping
    public List<UserResponse> getAll(@RequestParam(required = false) Role role) {
        return userService.getAll(role);
    }

    @Operation(summary = "Vérifier la validité du permis d'un client (appelé par Reservation via OpenFeign)")
    @ApiResponse(responseCode = "200", description = "Résultat de la vérification")
    @ApiResponse(responseCode = "400", description = "L'utilisateur n'est pas un client")
    @ApiResponse(responseCode = "404", description = "Utilisateur introuvable")
    @GetMapping("/{id}/permis-validite")
    public PermisValiditeResponse verifierPermis(
            @PathVariable Long id,
            @Parameter(description = "Date à vérifier (par défaut : aujourd'hui), ex. date de fin de location")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return userService.verifierPermis(id, date);
    }
}
