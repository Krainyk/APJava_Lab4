package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Year;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class CarTest {
    private String vin() {
        return "VIN-" + java.util.UUID.randomUUID().toString().substring(0, 12);
    }

    private Client owner() {
        return new Client("Ivan", "+380501112233");
    }

    @Test
    void shouldCreateValidCar() {
        Car car = new Car(vin(), "Audi", "RS6", 2020, owner());
        assertNotNull(car);
    }

    @Test
    void shouldTrimAndUppercaseVin() {
        Car car = new Car("  vin-test-123  ", "Audi", "RS6", 2020, owner());
        assertEquals("VIN-TEST-123", car.getVinCode());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldRejectBlankVin(String vin) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Car(vin, "Audi", "RS6", 2020, owner()));
        assertFalse(exception.getMessage().isBlank());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldRejectBlankBrand(String brand) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Car(vin(), brand, "RS6", 2020, owner()));
        assertFalse(exception.getMessage().isBlank());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void shouldRejectBlankModel(String model) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Car(vin(), "Audi", model, 2020, owner()));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldRejectNullOwner() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Car(vin(), "Audi", "RS6", 2020, null));
        assertFalse(exception.getMessage().isBlank());
    }

    @ParameterizedTest
    @ValueSource(ints = {1886, 2026})
    void shouldAcceptYearBoundaries(int year) {
        Car car = new Car(vin(), "Audi", "RS6", year, owner());
        assertNotNull(car);
    }

    @Test
    void shouldRejectYearsOutsideBoundaries() {
        int currentYear = Year.now().getValue();
        IllegalArgumentException lowerBoundException = assertThrows(IllegalArgumentException.class,
                () -> new Car(vin(), "Audi", "RS6", 1885, owner()));
        IllegalArgumentException upperBoundException = assertThrows(IllegalArgumentException.class,
                () -> new Car(vin(), "Audi", "RS6", currentYear + 2, owner()));
        assertFalse(lowerBoundException.getMessage().isBlank());
        assertFalse(upperBoundException.getMessage().isBlank());
    }

    @Test
    void shouldAcceptCurrentYearPlusOneAndRejectPlusTwoAccordingToRequirement() {
        int currentYear = Year.now().getValue();
        assertDoesNotThrow(() -> new Car(vin(), "Audi", "RS6", currentYear + 1, owner()));
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Car(vin(), "Audi", "RS6", currentYear + 2, owner()));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldReturnOwner() {
        Client owner = owner();
        Car car = new Car(vin(), "Audi", "RS6", 2020, owner);
        assertSame(owner, car.getOwner());
    }
}
