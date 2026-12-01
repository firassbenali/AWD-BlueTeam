package tn.esprit.vehicleservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "label is required")
        @Size(max = 100, message = "label max length is 100")
        String label,
        @Size(max = 500, message = "description max length is 500")
        String description
) {
}
