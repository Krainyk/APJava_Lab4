package pricing;

import domain.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class PriceCalculatorTest {

    private RepairOrder orderWith(Client owner, String parts, String labor) {
        Car car = new Car("VIN" + System.nanoTime(), "Audi", "RS6", 2020, owner);
        RepairOrder order = new RepairOrder(car);
        if (parts != null) {
            order.addJob(new Job("Job", new BigDecimal(parts), new BigDecimal(labor)));
        }
        return order;
    }

    @Test
    void shouldReturnZeroForEmptyOrder() {
        PriceCalculator calc = new PriceCalculator(new BigDecimal("300"));
        RepairOrder order = orderWith(new Client("Vlad", "+380501111111"), null, null);
        BigDecimal result = calc.calculateFinalPrice(order);
        assertEquals(new BigDecimal("0.00"), result);
    }

    @Test
    void shouldApplySeparateDiscountsForCorporateClient() {
        Client corp = new CorporateClient("Oleh", "+380502222222", "LLC",
                new BigDecimal("10"), new BigDecimal("20"));
        PriceCalculator calc = new PriceCalculator(new BigDecimal("300"));
        BigDecimal result = calc.calculateFinalPrice(orderWith(corp, "1000", "500"));
        assertEquals(new BigDecimal("1300.00"), result);
    }

    @ParameterizedTest
    @CsvSource({
            "100, 50, 300.00",
            "200, 100, 300.00",
            "200, 101, 301.00",
            "1000, 500, 1500.00"
    })
    void shouldApplyMinimumPrice(String parts, String labor, String expected) {
        PriceCalculator calc = new PriceCalculator(new BigDecimal("300"));
        RepairOrder order = orderWith(new Client("Vlad", "+380501111111"), parts, labor);
        BigDecimal result = calc.calculateFinalPrice(order);
        assertEquals(new BigDecimal(expected), result);
    }

    @Test
    void shouldRejectNegativeMinimumPrice() {
        assertThrows(IllegalArgumentException.class,
                () -> new PriceCalculator(new BigDecimal("-1")));
    }

    @Test
    void shouldRejectNullOrder() {
        PriceCalculator calc = new PriceCalculator(BigDecimal.ZERO);
        assertThrows(IllegalArgumentException.class, () -> calc.calculateFinalPrice(null));
    }
}