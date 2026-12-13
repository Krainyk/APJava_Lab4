package dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record JobRequest(
        @NotBlank String description,
        @NotNull @PositiveOrZero BigDecimal partsPrice,
        @NotNull @PositiveOrZero BigDecimal laborPrice) {
}
