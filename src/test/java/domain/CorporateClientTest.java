package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class CorporateClientTest {
    private CorporateClient client(BigDecimal parts, BigDecimal labor) {
        return new CorporateClient("Olena", "+380671234567", "Auto LLC", parts, labor);
    }

    @Test
    void shouldCreateValidCorporateClient() {
        CorporateClient client = client(new BigDecimal("10"), new BigDecimal("20"));
        assertEquals(0, client.getPartsDiscountPercent().compareTo(new BigDecimal("10")));
        assertEquals(0, client.getLaborDiscountPercent().compareTo(new BigDecimal("20")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void shouldRejectBlankCompanyName(String name) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new CorporateClient("Olena", "+380671234567", name,
                        BigDecimal.ZERO, BigDecimal.ZERO));
        assertFalse(exception.getMessage().isBlank());
    }

    @ParameterizedTest
    @ValueSource(strings = {"150", "-1"})
    @NullSource
    void shouldRejectInvalidPartsDiscount(BigDecimal discount) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> client(discount, BigDecimal.ZERO));
        assertFalse(exception.getMessage().isBlank());
    }

    @ParameterizedTest
    @ValueSource(strings = {"150", "-1"})
    @NullSource
    void shouldRejectInvalidLaborDiscount(BigDecimal discount) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> client(BigDecimal.ZERO, discount));
        assertFalse(exception.getMessage().isBlank());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "100"})
    void shouldAcceptPartsDiscountBoundaries(String discount) {
        CorporateClient client = client(new BigDecimal(discount), BigDecimal.ZERO);
        assertEquals(0, client.getPartsDiscountPercent().compareTo(new BigDecimal(discount)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "100"})
    void shouldAcceptLaborDiscountBoundaries(String discount) {
        CorporateClient client = client(BigDecimal.ZERO, new BigDecimal(discount));
        assertEquals(0, client.getLaborDiscountPercent().compareTo(new BigDecimal(discount)));
    }

    @Test
    void shouldReturnGivenDiscounts() {
        CorporateClient client = client(new BigDecimal("12.50"), new BigDecimal("7.25"));
        assertEquals(0, client.getPartsDiscountPercent().compareTo(new BigDecimal("12.50")));
        assertEquals(0, client.getLaborDiscountPercent().compareTo(new BigDecimal("7.25")));
    }

    @Test
    void shouldIncludeCompanyNameInToString() {
        CorporateClient client = client(BigDecimal.ZERO, BigDecimal.ZERO);
        assertTrue(client.toString().contains("Auto LLC"));
    }
}
