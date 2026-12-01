package tn.esprit.vehicleservice.dto;

import tn.esprit.vehicleservice.entity.VehicleStatus;

public record AvailabilityResponse(
        Long vehicleId,
        VehicleStatus status,
        boolean available
) {
}
