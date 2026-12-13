package dto;

import java.math.BigDecimal;
import java.util.UUID;

public record JobResponse(
        UUID id,
        String description,
        BigDecimal partsPrice,
        BigDecimal laborPrice,
        boolean completed) {
}
