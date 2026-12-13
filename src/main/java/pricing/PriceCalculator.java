package pricing;

import domain.Client;
import domain.Job;
import domain.RepairOrder;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

@Component
public class PriceCalculator {
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final BigDecimal minimumPrice;

    public PriceCalculator(@Value("${autoservice.minimum-price:300}") BigDecimal minimumPrice) {
        if (minimumPrice == null || minimumPrice.signum() < 0) {
            throw new IllegalArgumentException("Minimum price cannot be null or negative");
        }
        this.minimumPrice = minimumPrice;
    }

    public BigDecimal calculateFinalPrice(RepairOrder order) {
        // Without an order, the owner and price components cannot be determined.
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null");
        }

        if (order.getJobs().isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        Client owner = order.getCar().getOwner();
        BigDecimal partsDiscount = owner.getPartsDiscountPercent();
        BigDecimal laborDiscount = owner.getLaborDiscountPercent();

        BigDecimal total = order.getJobs().stream()
                .flatMap(job -> java.util.stream.Stream.of(
                        applyDiscount(job.getPartsPrice(), partsDiscount),
                        applyDiscount(job.getJobPrice(), laborDiscount)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        total = total.setScale(2, RoundingMode.HALF_UP);

        if (total.compareTo(minimumPrice) < 0) {
            return minimumPrice.setScale(2, RoundingMode.HALF_UP);
        }
        return total;
    }

    private BigDecimal applyDiscount(BigDecimal price, BigDecimal percent) {
        return price.multiply(HUNDRED.subtract(percent))
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }
}