package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class ClientTest {
    @Test
    void shouldCreateValidClient() {
        Client client = new Client("Ivan", "+380501112233");
        String text = client.toString();
        assertTrue(text.contains("Ivan"));
        assertTrue(text.contains("+380501112233"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldRejectBlankName(String name) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Client(name, "+380501112233"));
        assertFalse(exception.getMessage().isBlank());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldRejectBlankPhone(String phone) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Client("Ivan", phone));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldUseZeroDiscountsByDefault() {
        Client client = new Client("Ivan", "+380501112233");
        assertEquals(0, client.getPartsDiscountPercent().compareTo(java.math.BigDecimal.ZERO));
        assertEquals(0, client.getLaborDiscountPercent().compareTo(java.math.BigDecimal.ZERO));
    }
}
