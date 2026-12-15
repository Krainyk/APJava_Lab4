package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class MechanicTest {
    @Test
    void shouldCreateValidMechanic() {
        Mechanic mechanic = new Mechanic("Petro", Specialization.ENGINE);
        assertTrue(mechanic.toString().contains("Petro"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldRejectBlankName(String name) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Mechanic(name, Specialization.ENGINE));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldRejectNullSpecialization() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Mechanic("Petro", null));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldIncludeSpecializationInText() {
        Mechanic mechanic = new Mechanic("Petro", Specialization.ELECTRICS);
        assertTrue(mechanic.toString().contains("ELECTRICS"));
    }
}
