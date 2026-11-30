package tn.esprit.vehicleservice.dto;

import jakarta.validation.constraints.NotNull;
import tn.esprit.vehicleservice.entity.VehicleStatus;

public record StatusUpdateRequest(
        @NotNull(message = "status is required")
        VehicleStatus status
) {
}
