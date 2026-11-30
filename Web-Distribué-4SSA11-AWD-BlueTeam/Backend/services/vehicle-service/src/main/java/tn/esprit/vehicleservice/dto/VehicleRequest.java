package tn.esprit.vehicleservice.dto;

import jakarta.validation.constraints.*;
import tn.esprit.vehicleservice.entity.VehicleStatus;

import java.math.BigDecimal;

public record VehicleRequest(
        @NotBlank(message = "plate is required")
        @Size(max = 30, message = "plate max length is 30")
        String plate,

        @NotBlank(message = "brand is required")
        @Size(max = 80, message = "brand max length is 80")
        String brand,

        @NotBlank(message = "model is required")
        @Size(max = 80, message = "model max length is 80")
        String model,

        @NotNull(message = "dailyRate is required")
        @DecimalMin(value = "0.01", message = "dailyRate must be positive")
        BigDecimal dailyRate,

        @NotNull(message = "status is required")
        VehicleStatus status,

        @NotNull(message = "seats is required")
        @Positive(message = "seats must be positive")
        Integer seats,

        @NotNull(message = "categoryId is required")
        Long categoryId
) {
}
