package tn.esprit.reservationservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.reservationservice.dto.ReservationRequest;
import tn.esprit.reservationservice.dto.ReservationResponse;
import tn.esprit.reservationservice.entity.ReservationStatus;
import tn.esprit.reservationservice.service.ReservationService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservation", description = "Gestion des réservations de véhicules")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Operation(summary = "Créer une réservation")
    @ApiResponse(responseCode = "201", description = "Réservation créée")
    @ApiResponse(responseCode = "400", description = "Requête ou permis invalide")
    @ApiResponse(responseCode = "404", description = "Client ou véhicule introuvable")
    @ApiResponse(responseCode = "409", description = "Véhicule indisponible ou chevauchement de dates")
    @PostMapping
    public ResponseEntity<ReservationResponse> create(@Valid @RequestBody ReservationRequest request) {
        ReservationResponse created = reservationService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/reservations/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Consulter une réservation par ID")
    @ApiResponse(responseCode = "200", description = "Réservation trouvée")
    @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    @GetMapping("/{id}")
    public ReservationResponse getById(@PathVariable Long id) {
        return reservationService.getById(id);
    }

    @Operation(summary = "Lister les réservations (filtres optionnels)")
    @GetMapping
    public List<ReservationResponse> getAll(
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long vehicleId,
            @RequestParam(required = false) ReservationStatus statut) {
        return reservationService.getAll(clientId, vehicleId, statut);
    }

    @Operation(summary = "Confirmer une réservation")
    @ApiResponse(responseCode = "200", description = "Réservation confirmée")
    @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    @ApiResponse(responseCode = "409", description = "Transition de statut invalide")
    @PatchMapping("/{id}/confirm")
    public ReservationResponse confirm(@PathVariable Long id) {
        return reservationService.confirm(id);
    }

    @Operation(summary = "Annuler une réservation")
    @PatchMapping("/{id}/cancel")
    public ReservationResponse cancel(@PathVariable Long id) {
        return reservationService.cancel(id);
    }

    @Operation(summary = "Terminer une réservation")
    @PatchMapping("/{id}/complete")
    public ReservationResponse complete(@PathVariable Long id) {
        return reservationService.complete(id);
    }

    @Operation(summary = "Marquer une réservation comme payée (appelé par Payment Service)")
    @PatchMapping("/{id}/pay")
    public ReservationResponse markAsPaid(@PathVariable Long id) {
        return reservationService.markAsPaid(id);
    }
}
