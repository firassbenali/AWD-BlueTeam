package tn.esprit.vehicleservice.dto;

import tn.esprit.vehicleservice.entity.VehicleStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VehicleResponse(
        Long id,
        String plate,
        String brand,
        String model,
        BigDecimal dailyRate,
        VehicleStatus status,
        Integer seats,
        Long categoryId,
        String categoryLabel,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
