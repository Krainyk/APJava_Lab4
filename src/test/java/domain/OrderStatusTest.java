package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class OrderStatusTest {
    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = {"CREATED", "DIAGNOSTICS", "APPROVED", "IN_PROGRESS"})
    void shouldHaveNonFinalStatuses(OrderStatus status) {
        assertNotEquals(OrderStatus.COMPLETED, status);
        assertNotEquals(OrderStatus.CANCELLED, status);
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = {"COMPLETED", "CANCELLED"})
    void shouldHaveFinalStatuses(OrderStatus status) {
        assertTrue(status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED);
    }

    @Test
    void shouldContainAllWorkflowStatuses() {
        OrderStatus[] statuses = OrderStatus.values();
        assertArrayEquals(new OrderStatus[] {OrderStatus.CREATED, OrderStatus.DIAGNOSTICS,
                OrderStatus.APPROVED, OrderStatus.IN_PROGRESS, OrderStatus.COMPLETED,
                OrderStatus.CANCELLED}, statuses);
    }

    @Test
    void shouldResolveStatusByName() {
        assertEquals(OrderStatus.IN_PROGRESS, OrderStatus.valueOf("IN_PROGRESS"));
    }

    @Test
    void shouldExposeCreatedAsInitialStatus() {
        assertEquals("CREATED", OrderStatus.CREATED.name());
    }

    @Test
    void shouldExposeCompletedAsFinalStatus() {
        assertEquals("COMPLETED", OrderStatus.COMPLETED.name());
    }

    @Test
    void shouldExposeCancelledAsFinalStatus() {
        assertEquals("CANCELLED", OrderStatus.CANCELLED.name());
    }

    @Test
    void shouldKeepWorkflowOrder() {
        assertTrue(OrderStatus.CREATED.ordinal() < OrderStatus.COMPLETED.ordinal());
        assertTrue(OrderStatus.IN_PROGRESS.ordinal() < OrderStatus.CANCELLED.ordinal());
    }
}
