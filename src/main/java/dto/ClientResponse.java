package dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ClientResponse(
        UUID id,
        String name,
        String phone,
        String companyName,
        BigDecimal partsDiscountPercent,
        BigDecimal laborDiscountPercent) {
}
