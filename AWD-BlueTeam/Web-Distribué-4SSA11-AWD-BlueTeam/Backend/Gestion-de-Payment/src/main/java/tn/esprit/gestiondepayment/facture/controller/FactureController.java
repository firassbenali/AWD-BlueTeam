package tn.esprit.gestiondepayment.facture.controller;

import tn.esprit.gestiondepayment.facture.dto.FactureRequest;
import tn.esprit.gestiondepayment.facture.dto.FactureResponse;
import tn.esprit.gestiondepayment.facture.entity.StatutFacture;
import tn.esprit.gestiondepayment.facture.service.FactureService;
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
@RequestMapping("/api/factures")
@Tag(name = "Factures", description = "Manage invoices")
public class FactureController {

    private final FactureService factureService;

    public FactureController(FactureService factureService) {
        this.factureService = factureService;
    }

    @GetMapping
    @Operation(summary = "List invoices", description = "Both filters are optional; newest invoices first.")
    @ApiResponse(responseCode = "200", description = "List of invoices")
    @ApiResponse(responseCode = "400", description = "Invalid filter value",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<FactureResponse> findAll(
            @Parameter(description = "Only invoices of this reservation") @RequestParam(required = false) Long reservationId,
            @Parameter(description = "Only invoices with this status") @RequestParam(required = false) StatutFacture statut) {
        return factureService.search(reservationId, statut);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an invoice by id")
    @ApiResponse(responseCode = "200", description = "Invoice found")
    @ApiResponse(responseCode = "404", description = "Invoice not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public FactureResponse findById(@Parameter(description = "Invoice id") @PathVariable String id) {
        return factureService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Create an invoice",
            description = "The number is generated, VAT and TTC are computed, the status starts at EMISE.")
    @ApiResponse(responseCode = "201", description = "Invoice created")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<FactureResponse> create(@Valid @RequestBody FactureRequest request) {
        FactureResponse created = factureService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an invoice", description = "Only allowed while the status is EMISE; VAT and TTC are recomputed.")
    @ApiResponse(responseCode = "200", description = "Invoice updated")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Invoice not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Invoice is no longer EMISE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public FactureResponse update(@Parameter(description = "Invoice id") @PathVariable String id,
                                  @Valid @RequestBody FactureRequest request) {
        return factureService.update(id, request);
    }

    @PostMapping("/{id}/reglement")
    @Operation(summary = "Mark an invoice as paid", description = "EMISE -> PAYEE.")
    @ApiResponse(responseCode = "200", description = "Invoice marked as paid")
    @ApiResponse(responseCode = "404", description = "Invoice not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Invoice is not EMISE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public FactureResponse regler(@Parameter(description = "Invoice id") @PathVariable String id) {
        return factureService.regler(id);
    }

    @PostMapping("/{id}/annulation")
    @Operation(summary = "Cancel an invoice", description = "EMISE -> ANNULEE.")
    @ApiResponse(responseCode = "200", description = "Invoice cancelled")
    @ApiResponse(responseCode = "404", description = "Invoice not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Invoice is not EMISE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public FactureResponse annuler(@Parameter(description = "Invoice id") @PathVariable String id) {
        return factureService.annuler(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an invoice", description = "Only EMISE or ANNULEE invoices can be deleted.")
    @ApiResponse(responseCode = "204", description = "Invoice deleted")
    @ApiResponse(responseCode = "404", description = "Invoice not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Invoice is PAYEE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(description = "Invoice id") @PathVariable String id) {
        factureService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
