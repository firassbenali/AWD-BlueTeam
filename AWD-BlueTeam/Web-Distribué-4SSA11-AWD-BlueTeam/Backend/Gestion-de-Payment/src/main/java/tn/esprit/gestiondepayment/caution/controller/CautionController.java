package tn.esprit.gestiondepayment.caution.controller;

import tn.esprit.gestiondepayment.caution.dto.CautionRequest;
import tn.esprit.gestiondepayment.caution.dto.CautionResponse;
import tn.esprit.gestiondepayment.caution.dto.RetenueRequest;
import tn.esprit.gestiondepayment.caution.entity.StatutCaution;
import tn.esprit.gestiondepayment.caution.service.CautionService;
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
@RequestMapping("/api/cautions")
@Tag(name = "Cautions", description = "Manage security deposits")
public class CautionController {

    private final CautionService cautionService;

    public CautionController(CautionService cautionService) {
        this.cautionService = cautionService;
    }

    @GetMapping
    @Operation(summary = "List deposits", description = "Both filters are optional; newest deposits first.")
    @ApiResponse(responseCode = "200", description = "List of deposits")
    @ApiResponse(responseCode = "400", description = "Invalid filter value",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<CautionResponse> findAll(
            @Parameter(description = "Only deposits of this reservation") @RequestParam(required = false) Long reservationId,
            @Parameter(description = "Only deposits with this status") @RequestParam(required = false) StatutCaution statut) {
        return cautionService.search(reservationId, statut);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a deposit by id")
    @ApiResponse(responseCode = "200", description = "Deposit found")
    @ApiResponse(responseCode = "404", description = "Deposit not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public CautionResponse findById(@Parameter(description = "Deposit id") @PathVariable String id) {
        return cautionService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Block a deposit", description = "The deposit starts with status BLOQUEE.")
    @ApiResponse(responseCode = "201", description = "Deposit created")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "The reservation already has an active deposit",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<CautionResponse> create(@Valid @RequestBody CautionRequest request) {
        CautionResponse created = cautionService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a deposit", description = "Only allowed while the status is BLOQUEE.")
    @ApiResponse(responseCode = "200", description = "Deposit updated")
    @ApiResponse(responseCode = "400", description = "Invalid input",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Deposit not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Deposit is no longer BLOQUEE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public CautionResponse update(@Parameter(description = "Deposit id") @PathVariable String id,
                                  @Valid @RequestBody CautionRequest request) {
        return cautionService.update(id, request);
    }

    @PostMapping("/{id}/retenue")
    @Operation(summary = "Withhold part of a deposit", description = "BLOQUEE -> RETENUE (e.g. after a claim).")
    @ApiResponse(responseCode = "200", description = "Amount withheld")
    @ApiResponse(responseCode = "400", description = "Invalid amount",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Deposit not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Deposit is not BLOQUEE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public CautionResponse retenir(@Parameter(description = "Deposit id") @PathVariable String id,
                                   @Valid @RequestBody RetenueRequest request) {
        return cautionService.retenir(id, request);
    }

    @PostMapping("/{id}/restitution")
    @Operation(summary = "Return a deposit", description = "BLOQUEE or RETENUE -> RESTITUEE.")
    @ApiResponse(responseCode = "200", description = "Deposit returned")
    @ApiResponse(responseCode = "404", description = "Deposit not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Deposit already returned",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public CautionResponse restituer(@Parameter(description = "Deposit id") @PathVariable String id) {
        return cautionService.restituer(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a deposit", description = "Only RESTITUEE deposits can be deleted.")
    @ApiResponse(responseCode = "204", description = "Deposit deleted")
    @ApiResponse(responseCode = "404", description = "Deposit not found",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Deposit is still BLOQUEE or RETENUE",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@Parameter(description = "Deposit id") @PathVariable String id) {
        cautionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
