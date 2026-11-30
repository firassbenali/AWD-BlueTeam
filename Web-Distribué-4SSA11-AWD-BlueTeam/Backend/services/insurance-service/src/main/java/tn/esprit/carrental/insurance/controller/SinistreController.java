package tn.esprit.carrental.insurance.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.carrental.insurance.dto.SinistreRequest;
import tn.esprit.carrental.insurance.dto.SinistreResponse;
import tn.esprit.carrental.insurance.dto.StatutRequest;
import tn.esprit.carrental.insurance.entity.StatutSinistre;
import tn.esprit.carrental.insurance.service.SinistreService;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
@Tag(name = "Sinistres", description = "Déclaration et suivi des sinistres")
public class SinistreController {

    private final SinistreService sinistreService;

    public SinistreController(SinistreService sinistreService) {
        this.sinistreService = sinistreService;
    }

    @GetMapping
    @Operation(summary = "Lister les sinistres (filtres optionnels : ?statut=... ou ?clientId=...)")
    @ApiResponse(responseCode = "200", description = "Liste des sinistres")
    public List<SinistreResponse> findAll(@RequestParam(required = false) StatutSinistre statut,
                                          @RequestParam(required = false) Long clientId) {
        return sinistreService.findAll(statut, clientId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un sinistre")
    @ApiResponse(responseCode = "200", description = "Sinistre trouvé")
    @ApiResponse(responseCode = "404", description = "Sinistre introuvable")
    public SinistreResponse findById(@PathVariable Long id) {
        return sinistreService.findById(id);
    }

    @GetMapping("/reservation/{reservationId}")
    @Operation(summary = "Sinistres d'une réservation")
    @ApiResponse(responseCode = "200", description = "Liste (éventuellement vide)")
    public List<SinistreResponse> findByReservation(@PathVariable Long reservationId) {
        return sinistreService.findByReservation(reservationId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Déclarer un sinistre (AGENT)")
    @ApiResponse(responseCode = "201", description = "Sinistre déclaré (statut DECLARE)")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Formule d'assurance introuvable")
    public SinistreResponse declare(@Valid @RequestBody SinistreRequest request) {
        return sinistreService.declare(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un sinistre (seulement au statut DECLARE)")
    @ApiResponse(responseCode = "200", description = "Sinistre modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Sinistre ou formule introuvable")
    @ApiResponse(responseCode = "409", description = "Sinistre déjà en traitement")
    public SinistreResponse update(@PathVariable Long id, @Valid @RequestBody SinistreRequest request) {
        return sinistreService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Changer le statut : DECLARE -> EN_EXPERTISE -> ACCEPTE | REFUSE -> CLOTURE")
    @ApiResponse(responseCode = "200", description = "Statut modifié")
    @ApiResponse(responseCode = "400", description = "Statut invalide")
    @ApiResponse(responseCode = "404", description = "Sinistre introuvable")
    @ApiResponse(responseCode = "409", description = "Transition de statut interdite")
    public SinistreResponse changeStatus(@PathVariable Long id, @Valid @RequestBody StatutRequest request) {
        return sinistreService.changeStatus(id, request.statut());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un sinistre (seulement au statut DECLARE)")
    @ApiResponse(responseCode = "204", description = "Sinistre supprimé")
    @ApiResponse(responseCode = "404", description = "Sinistre introuvable")
    @ApiResponse(responseCode = "409", description = "Sinistre déjà en traitement")
    public void delete(@PathVariable Long id) {
        sinistreService.delete(id);
    }
}
