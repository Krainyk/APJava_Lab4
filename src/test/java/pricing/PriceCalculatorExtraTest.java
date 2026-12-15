package pricing;

import domain.Car;
import domain.Client;
import domain.CorporateClient;
import domain.Job;
import domain.RepairOrder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class PriceCalculatorExtraTest {
    private String vin() {
        return "VIN-" + java.util.UUID.randomUUID().toString().substring(0, 12);
    }

    private RepairOrder orderWith(CorporateClient owner) {
        return new RepairOrder(new Car(vin(), "Audi", "RS6", 2020, owner));
    }

    private RepairOrder orderWith(Client owner) {
        return new RepairOrder(new Car(vin(), "Audi", "RS6", 2020, owner));
    }

    @ParameterizedTest
    @CsvSource({
            "0, 0, 100, 50, 150.00",
            "100, 100, 100, 50, 0.00",
            "10, 0, 100, 50, 140.00",
            "0, 20, 100, 50, 140.00",
            "12.5, 12.5, 33.33, 33.33, 58.32"
    })
    void shouldApplyCorporateDiscountTable(String partsDiscount, String laborDiscount,
                                            String parts, String labor, String expected) {
        CorporateClient client = new CorporateClient("Olena", "+380671234567", "LLC",
                new BigDecimal(partsDiscount), new BigDecimal(laborDiscount));
        RepairOrder order = orderWith(client);
        order.addJob(new Job("Job", new BigDecimal(parts), new BigDecimal(labor)));
        BigDecimal result = new PriceCalculator(BigDecimal.ZERO).calculateFinalPrice(order);
        assertEquals(0, result.compareTo(new BigDecimal(expected)));
    }

    @Test
    void shouldSumSeveralJobsBeforeRounding() {
        RepairOrder order = orderWith(new Client("Ivan", "+380501112233"));
        order.addJob(new Job("First", new BigDecimal("10.10"), new BigDecimal("20.20")));
        order.addJob(new Job("Second", new BigDecimal("30.30"), new BigDecimal("40.40")));
        assertEquals(0, new PriceCalculator(BigDecimal.ZERO).calculateFinalPrice(order)
                .compareTo(new BigDecimal("101.00")));
    }

    @Test
    void shouldAcceptZeroMinimumForEverything() {
        RepairOrder order = orderWith(new Client("Ivan", "+380501112233"));
        order.addJob(new Job("Job", BigDecimal.ZERO, BigDecimal.ZERO));
        assertEquals(0, new PriceCalculator(BigDecimal.ZERO).calculateFinalPrice(order)
                .compareTo(new BigDecimal("0.00")));
    }

    @Test
    void shouldApplyMinimumOnlyBelowCalculatedPrice() {
        RepairOrder order = orderWith(new Client("Ivan", "+380501112233"));
        order.addJob(new Job("Job", new BigDecimal("100"), new BigDecimal("50")));
        assertEquals(0, new PriceCalculator(new BigDecimal("149.99")).calculateFinalPrice(order)
                .compareTo(new BigDecimal("150.00")));
        assertEquals(0, new PriceCalculator(new BigDecimal("150.01")).calculateFinalPrice(order)
                .compareTo(new BigDecimal("150.01")));
    }

    @Test
    void shouldRejectNullMinimum() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new PriceCalculator(null));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldApplyPartsAndLaborDiscountSeparately() {
        CorporateClient client = new CorporateClient("Olena", "+380671234567", "LLC",
                new BigDecimal("50"), new BigDecimal("10"));
        RepairOrder order = orderWith(client);
        order.addJob(new Job("Job", new BigDecimal("100"), new BigDecimal("100")));
        assertEquals(0, new PriceCalculator(BigDecimal.ZERO).calculateFinalPrice(order)
                .compareTo(new BigDecimal("140.00")));
    }
}
