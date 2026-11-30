package tn.esprit.reservationservice.dto;

/** DTO miroir de Vehicle Service (OpenFeign) pour la disponibilité. */
public record AvailabilityResponse(
        Long vehicleId,
        String status,
        boolean available
) {
}
