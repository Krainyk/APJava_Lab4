package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class JobTest {
    @Test
    void shouldCreateValidJob() {
        Job job = new Job("Oil change", new BigDecimal("100.00"), new BigDecimal("50.00"));
        assertFalse(job.isCompleted());
    }

    @Test
    void shouldCalculateTotalCost() {
        Job job = new Job("Repair", new BigDecimal("100.00"), new BigDecimal("50.00"));
        assertEquals(0, job.totalCost().compareTo(new BigDecimal("150.00")));
    }

    @Test
    void shouldAllowZeroCosts() {
        Job job = new Job("Diagnostics", BigDecimal.ZERO, BigDecimal.ZERO);
        assertEquals(0, job.totalCost().compareTo(BigDecimal.ZERO));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "-0.01"})
    @NullSource
    void shouldRejectNegativeOrNullPartsPrice(BigDecimal price) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Job("Repair", price, BigDecimal.ONE));
        assertFalse(exception.getMessage().isBlank());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "-0.01"})
    @NullSource
    void shouldRejectNegativeOrNullLaborPrice(BigDecimal price) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Job("Repair", BigDecimal.ONE, price));
        assertFalse(exception.getMessage().isBlank());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    @NullSource
    void shouldRejectBlankDescription(String description) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Job(description, BigDecimal.ONE, BigDecimal.ONE));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldAllowZeroDurationEquivalentWithoutDurationField() {
        Job job = new Job("Repair without duration", BigDecimal.ZERO, BigDecimal.ZERO);
        assertEquals(0, job.totalCost().compareTo(BigDecimal.ZERO));
    }

    @Test
    void shouldMarkJobCompleted() {
        Job job = new Job("Repair", BigDecimal.ONE, BigDecimal.ONE);
        job.markCompleted();
        assertTrue(job.isCompleted());
    }

    @Test
    void shouldRejectMarkingCompletedJobTwice() {
        Job job = new Job("Repair", BigDecimal.ONE, BigDecimal.ONE);
        job.markCompleted();
        IllegalStateException exception = assertThrows(IllegalStateException.class, job::markCompleted);
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldRemainIncompleteWhenCreated() {
        Job job = new Job("Repair", BigDecimal.ONE, BigDecimal.ONE);
        assertFalse(job.isCompleted());
    }
}
