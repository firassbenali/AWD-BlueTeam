package tn.esprit.reservationservice.dto;

import java.math.BigDecimal;

/** DTO miroir de Vehicle Service (OpenFeign) pour le tarif journalier et les détails. */
public record VehicleResponse(
        Long id,
        String plate,
        String brand,
        String model,
        BigDecimal dailyRate,
        String status,
        Integer seats,
        Long categoryId,
        String categoryLabel
) {
}
