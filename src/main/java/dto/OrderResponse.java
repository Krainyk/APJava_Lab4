package dto;

import domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String carVin,
        OrderStatus status,
        UUID mechanicId,
        List<JobResponse> jobs,
        BigDecimal finalPrice,
        LocalDateTime completedAt,
        BigDecimal basePrice) {
}
