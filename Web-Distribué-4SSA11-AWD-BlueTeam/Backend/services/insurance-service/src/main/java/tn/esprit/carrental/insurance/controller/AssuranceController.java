package tn.esprit.carrental.insurance.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.carrental.insurance.dto.AssuranceRequest;
import tn.esprit.carrental.insurance.dto.AssuranceResponse;
import tn.esprit.carrental.insurance.dto.PrixAssuranceResponse;
import tn.esprit.carrental.insurance.service.AssuranceService;

import java.util.List;

@RestController
@RequestMapping("/api/insurances")
@Tag(name = "Assurances", description = "Gestion des formules d'assurance")
public class AssuranceController {

    private final AssuranceService assuranceService;

    public AssuranceController(AssuranceService assuranceService) {
        this.assuranceService = assuranceService;
    }

    @GetMapping
    @Operation(summary = "Lister les formules (actives par défaut, ?activeOnly=false pour toutes)")
    @ApiResponse(responseCode = "200", description = "Liste des formules")
    public List<AssuranceResponse> findAll(@RequestParam(defaultValue = "true") boolean activeOnly) {
        return assuranceService.findAll(activeOnly);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Détail d'une formule (appelé par le Reservation Service via OpenFeign)")
    @ApiResponse(responseCode = "200", description = "Formule trouvée")
    @ApiResponse(responseCode = "404", description = "Formule introuvable")
    public AssuranceResponse findById(@PathVariable Long id) {
        return assuranceService.findById(id);
    }

    @GetMapping("/{id}/prix")
    @Operation(summary = "Calculer le prix de l'assurance pour une location (utilisable par Reservation)")
    @ApiResponse(responseCode = "200", description = "Prix calculé : prixParJour x nbJours")
    @ApiResponse(responseCode = "400", description = "nbJours manquant ou inférieur à 1")
    @ApiResponse(responseCode = "404", description = "Formule introuvable")
    @ApiResponse(responseCode = "409", description = "Formule désactivée")
    public PrixAssuranceResponse calculerPrix(@PathVariable Long id, @RequestParam int nbJours) {
        return assuranceService.calculerPrix(id, nbJours);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une formule (ADMIN)")
    @ApiResponse(responseCode = "201", description = "Formule créée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "409", description = "Nom de formule déjà utilisé")
    public AssuranceResponse create(@Valid @RequestBody AssuranceRequest request) {
        return assuranceService.create(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une formule (ADMIN)")
    @ApiResponse(responseCode = "200", description = "Formule modifiée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Formule introuvable")
    @ApiResponse(responseCode = "409", description = "Nom de formule déjà utilisé")
    public AssuranceResponse update(@PathVariable Long id, @Valid @RequestBody AssuranceRequest request) {
        return assuranceService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Désactiver une formule (suppression logique, ADMIN)")
    @ApiResponse(responseCode = "204", description = "Formule désactivée")
    @ApiResponse(responseCode = "404", description = "Formule introuvable")
    public void deactivate(@PathVariable Long id) {
        assuranceService.deactivate(id);
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Réactiver une formule (ADMIN)")
    @ApiResponse(responseCode = "200", description = "Formule réactivée")
    @ApiResponse(responseCode = "404", description = "Formule introuvable")
    public AssuranceResponse activate(@PathVariable Long id) {
        return assuranceService.activate(id);
    }
}
