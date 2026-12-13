package dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CarRequest(
        @NotBlank String vin,
        @NotBlank String brand,
        @NotBlank String model,
        @NotNull @Min(1886) Integer year,
        @NotNull UUID ownerId) {
}
