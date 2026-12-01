package tn.esprit.gestiondepayment.paiement.controller;

import tn.esprit.gestiondepayment.paiement.dto.PaiementRequest;
import tn.esprit.gestiondepayment.paiement.dto.PaiementResponse;
import tn.esprit.gestiondepayment.paiement.dto.PaiementUpdateRequest;
import tn.esprit.gestiondepayment.paiement.entity.StatutPaiement;
import tn.esprit.gestiondepayment.paiement.service.PaiementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/paiements")
@Tag(name = "Paiements", description = "Manage payments")
public class PaiementController {

    private final PaiementService paiementService;

    public PaiementController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @GetMapping
    @Operation(summary = "List payments", description = "Both filters are optional; newest payments first.")
    @ApiResponse(responseCode = "200", description = "List of payments")
    @ApiResponse(responseCode = "400", description = "Invalid filter value",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<PaiementResponse> findAll(
            @Parameter(description = "Only payments of this reservation") @RequestParam(required = false) Long reservationId,
            @Parameter(description = "Only payments with this status") @RequestParam(required = false) StatutPaiement statut) {
        return paiementService.search(reservationId, statut);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a payment by id")
    @ApiResponse(responseCode = "200", description = "Payment found")
    @ApiResponse(responseCode = "404", description = "Payment not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public PaiementResponse findById(@Parameter(description = "Payment id") @PathVariable String id) {
        return paiementService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Create a payment", description = "The payment starts with status EN_ATTENTE.")
    @ApiResponse(responseCode = "201", description = "Payment created")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Reservation not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Reference already used",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<PaiementResponse> create(@Valid @RequestBody PaiementRequest request) {
        PaiementResponse created = paiementService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a payment", description = "Only allowed while the status is EN_ATTENTE.")
    @ApiResponse(responseCode = "200", description = "Payment updated")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Payment not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Payment is no longer EN_ATTENTE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public PaiementResponse update(@Parameter(description = "Payment id") @PathVariable String id,
                                   @Valid @RequestBody PaiementUpdateRequest request) {
        return paiementService.update(id, request);
    }

    @PostMapping("/{id}/validation")
    @Operation(summary = "Validate a payment", description = "EN_ATTENTE -> VALIDE.")
    @ApiResponse(responseCode = "200", description = "Payment validated")
    @ApiResponse(responseCode = "404", description = "Payment not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Payment is not EN_ATTENTE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public PaiementResponse valider(@Parameter(description = "Payment id") @PathVariable String id) {
        return paiementService.valider(id);
    }

    @PostMapping("/{id}/remboursement")
    @Operation(summary = "Refund a payment", description = "VALIDE -> REMBOURSE.")
    @ApiResponse(responseCode = "200", description = "Payment refunded")
    @ApiResponse(responseCode = "404", description = "Payment not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Payment is not VALIDE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public PaiementResponse rembourser(@Parameter(description = "Payment id") @PathVariable String id) {
        return paiementService.rembourser(id);
    }

    @PostMapping("/{id}/echec")
    @Operation(summary = "Mark a payment as failed", description = "EN_ATTENTE -> ECHOUE.")
    @ApiResponse(responseCode = "200", description = "Payment marked as failed")
    @ApiResponse(responseCode = "404", description = "Payment not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Payment is not EN_ATTENTE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public PaiementResponse marquerEchoue(@Parameter(description = "Payment id") @PathVariable String id) {
        return paiementService.marquerEchoue(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a payment", description = "Only EN_ATTENTE or ECHOUE payments can be deleted.")
    @ApiResponse(responseCode = "204", description = "Payment deleted")
    @ApiResponse(responseCode = "404", description = "Payment not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Payment is VALIDE or REMBOURSE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(description = "Payment id") @PathVariable String id) {
        paiementService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
