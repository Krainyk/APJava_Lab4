package dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record ClientRequest(
        @NotBlank String name,
        @NotBlank String phone,
        String companyName,
        @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal partsDiscountPercent,
        @DecimalMin("0.0") @DecimalMax("100.0") BigDecimal laborDiscountPercent) {
}
