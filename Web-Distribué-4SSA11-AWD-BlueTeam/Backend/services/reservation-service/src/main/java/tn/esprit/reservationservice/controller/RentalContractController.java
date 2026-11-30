package tn.esprit.reservationservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.reservationservice.dto.RentalContractRequest;
import tn.esprit.reservationservice.dto.RentalContractResponse;
import tn.esprit.reservationservice.dto.RentalContractReturnRequest;
import tn.esprit.reservationservice.service.ReservationService;

import java.net.URI;

@RestController
@RequestMapping("/api/contracts")
@Tag(name = "RentalContract", description = "Gestion des contrats de location (départ et retour)")
public class RentalContractController {

    private final ReservationService reservationService;

    public RentalContractController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Operation(summary = "Créer un contrat de location (départ du véhicule)")
    @ApiResponse(responseCode = "201", description = "Contrat créé, réservation passée en EN_COURS")
    @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    @ApiResponse(responseCode = "409", description = "Contrat déjà existant ou statut invalide")
    @PostMapping
    public ResponseEntity<RentalContractResponse> create(@Valid @RequestBody RentalContractRequest request) {
        RentalContractResponse created = reservationService.createContract(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/contracts/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Consulter un contrat par ID")
    @GetMapping("/{id}")
    public RentalContractResponse getById(@PathVariable Long id) {
        return reservationService.getContractById(id);
    }

    @Operation(summary = "Consulter le contrat d'une réservation")
    @GetMapping("/reservation/{reservationId}")
    public RentalContractResponse getByReservationId(@PathVariable Long reservationId) {
        return reservationService.getContractByReservationId(reservationId);
    }

    @Operation(summary = "Enregistrer le retour du véhicule et clôturer la location")
    @PatchMapping("/{id}/return")
    public RentalContractResponse recordReturn(
            @PathVariable Long id,
            @Valid @RequestBody RentalContractReturnRequest request) {
        return reservationService.recordReturn(id, request);
    }
}
