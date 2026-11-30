package tn.esprit.vehicleservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.esprit.vehicleservice.dto.AvailabilityResponse;
import tn.esprit.vehicleservice.dto.StatusUpdateRequest;
import tn.esprit.vehicleservice.dto.VehicleRequest;
import tn.esprit.vehicleservice.dto.VehicleResponse;
import tn.esprit.vehicleservice.entity.VehicleStatus;
import tn.esprit.vehicleservice.service.VehicleService;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@Tag(name = "Vehicle", description = "Vehicle catalogue, availability and status")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    @Operation(summary = "List vehicles with optional filters")
    public List<VehicleResponse> getAll(
            @RequestParam(required = false) String plate,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) Integer seats,
            @RequestParam(required = false) BigDecimal minDailyRate,
            @RequestParam(required = false) BigDecimal maxDailyRate) {
        return vehicleService.getAll(plate, brand, model, categoryId, status, seats,
                minDailyRate, maxDailyRate);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one vehicle")
    public VehicleResponse getById(@PathVariable Long id) {
        return vehicleService.getById(id);
    }

    @PostMapping
    @Operation(summary = "Create a vehicle")
    public ResponseEntity<VehicleResponse> create(@Valid @RequestBody VehicleRequest request) {
        VehicleResponse created = vehicleService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/vehicles/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a vehicle")
    public VehicleResponse update(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        return vehicleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a vehicle")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vehicleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Change vehicle status")
    public VehicleResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return vehicleService.updateStatus(id, request.status());
    }

    @GetMapping("/{id}/availability")
    @Operation(summary = "Check vehicle availability")
    public AvailabilityResponse getAvailability(@PathVariable Long id) {
        return vehicleService.getAvailability(id);
    }
}
