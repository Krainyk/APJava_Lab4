package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class RepairOrderTest {
    private String vin() {
        return "VIN-" + java.util.UUID.randomUUID().toString().substring(0, 12);
    }

    private RepairOrder order() {
        return new RepairOrder(new Car(vin(), "Audi", "RS6", 2020,
                new Client("Ivan", "+380501112233")));
    }

    private Job job(String parts, String labor) {
        return new Job("Job", new BigDecimal(parts), new BigDecimal(labor));
    }

    private Mechanic mechanic() {
        return new Mechanic("Petro", Specialization.ENGINE);
    }

    private RepairOrder inProgress() {
        RepairOrder order = order();
        order.addJob(job("100", "50"));
        order.diagnose();
        order.approve();
        order.assignMechanic(mechanic());
        order.startWork();
        return order;
    }

    @Test
    void shouldStartCreatedAndActiveWithoutJobsOrMechanic() {
        RepairOrder order = order();
        assertEquals(OrderStatus.CREATED, order.getStatus());
        assertTrue(order.isActive());
        assertTrue(order.getJobs().isEmpty());
        assertNull(order.getMechanic());
    }

    @Test
    void shouldRejectNullCar() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new RepairOrder(null));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldAddJob() {
        RepairOrder order = order();
        Job job = job("10", "20");
        order.addJob(job);
        assertSame(job, order.getJobs().get(0));
    }

    @Test
    void shouldRejectNullJob() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> order().addJob(null));
        assertFalse(exception.getMessage().isBlank());
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = {"COMPLETED", "CANCELLED"})
    void shouldRejectAddingJobToFinalOrder(OrderStatus finalStatus) {
        RepairOrder order = order();
        if (finalStatus == OrderStatus.COMPLETED) {
            order.addJob(job("1", "1"));
            order.diagnose();
            order.approve();
            order.assignMechanic(mechanic());
            order.startWork();
            order.completeJob(order.getJobs().get(0));
            order.complete();
        } else {
            order.cancel();
        }
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> order.addJob(job("1", "1")));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldReturnUnmodifiableJobCopy() {
        RepairOrder order = order();
        order.addJob(job("1", "1"));
        List<Job> jobs = order.getJobs();
        assertThrows(UnsupportedOperationException.class, () -> jobs.add(job("2", "2")));
        assertEquals(1, order.getJobs().size());
    }

    @Test
    void shouldDiagnoseOnlyFromCreated() {
        RepairOrder order = order();
        order.diagnose();
        assertEquals(OrderStatus.DIAGNOSTICS, order.getStatus());
        IllegalStateException exception = assertThrows(IllegalStateException.class, order::diagnose);
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldApproveOnlyWithAtLeastOneJob() {
        RepairOrder order = order();
        order.diagnose();
        IllegalStateException exception = assertThrows(IllegalStateException.class, order::approve);
        assertFalse(exception.getMessage().isBlank());
        assertEquals(OrderStatus.DIAGNOSTICS, order.getStatus());
    }

    @Test
    void shouldApproveDiagnosedOrderWithJob() {
        RepairOrder order = order();
        order.addJob(job("1", "1"));
        order.diagnose();
        order.approve();
        assertEquals(OrderStatus.APPROVED, order.getStatus());
    }

    @Test
    void shouldRejectNullMechanic() {
        RepairOrder order = order();
        order.addJob(job("1", "1"));
        order.diagnose();
        order.approve();
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> order.assignMechanic(null));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldAssignMechanicOnlyWhenApproved() {
        RepairOrder order = order();
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> order.assignMechanic(mechanic()));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldStartWorkWithMechanic() {
        RepairOrder order = order();
        order.addJob(job("1", "1"));
        order.diagnose();
        order.approve();
        order.assignMechanic(mechanic());
        order.startWork();
        assertEquals(OrderStatus.IN_PROGRESS, order.getStatus());
    }

    @Test
    void shouldRejectStartWorkWithoutMechanic() {
        RepairOrder order = order();
        order.addJob(job("1", "1"));
        order.diagnose();
        order.approve();
        IllegalStateException exception = assertThrows(IllegalStateException.class, order::startWork);
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldCompleteJobOnlyInProgress() {
        RepairOrder order = order();
        Job job = job("1", "1");
        order.addJob(job);
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> order.completeJob(job));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldRejectNullCompleteJob() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> inProgress().completeJob(null));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldRejectJobFromAnotherOrder() {
        RepairOrder order = inProgress();
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> order.completeJob(job("1", "1")));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldCompleteWhenAllJobsAreDone() {
        RepairOrder order = inProgress();
        Job job = order.getJobs().get(0);
        order.completeJob(job);
        order.complete();
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertFalse(order.isActive());
    }

    @Test
    void shouldRejectCompleteWhenAnyJobIsIncomplete() {
        RepairOrder order = inProgress();
        IllegalStateException exception = assertThrows(IllegalStateException.class, order::complete);
        assertFalse(exception.getMessage().isBlank());
        assertEquals(OrderStatus.IN_PROGRESS, order.getStatus());
    }

    @ParameterizedTest
    @ValueSource(strings = {"CREATED", "DIAGNOSTICS", "APPROVED", "IN_PROGRESS"})
    void shouldCancelEveryNonFinalStatus(String statusName) {
        RepairOrder order = order();
        OrderStatus status = OrderStatus.valueOf(statusName);
        if (status == OrderStatus.DIAGNOSTICS || status == OrderStatus.APPROVED
                || status == OrderStatus.IN_PROGRESS) {
            order.addJob(job("1", "1"));
            order.diagnose();
        }
        if (status == OrderStatus.APPROVED || status == OrderStatus.IN_PROGRESS) {
            order.approve();
        }
        if (status == OrderStatus.IN_PROGRESS) {
            order.assignMechanic(mechanic());
            order.startWork();
        }
        order.cancel();
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertFalse(order.isActive());
    }

    @Test
    void shouldRejectCancellingFinalOrder() {
        RepairOrder order = order();
        order.cancel();
        IllegalStateException exception = assertThrows(IllegalStateException.class, order::cancel);
        assertFalse(exception.getMessage().isBlank());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "10", "25"})
    void shouldCalculateBaseTotal(String amount) {
        RepairOrder order = order();
        order.addJob(job(amount, "10"));
        order.addJob(job("20", amount));
        assertEquals(0, order.calculateBaseTotal().compareTo(new BigDecimal(amount).add(BigDecimal.TEN)
                .add(new BigDecimal("20")).add(new BigDecimal(amount))));
    }

    @Test
    void shouldKeepStatusWhenApprovalFails() {
        RepairOrder order = order();
        order.diagnose();
        assertThrows(IllegalStateException.class, order::approve);
        assertEquals(OrderStatus.DIAGNOSTICS, order.getStatus());
    }

    @Test
    void shouldCompleteFullHappyPath() {
        RepairOrder order = order();
        Job job = job("100", "50");
        order.addJob(job);
        order.diagnose();
        order.approve();
        order.assignMechanic(mechanic());
        order.startWork();
        order.completeJob(job);
        order.complete();
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertFalse(order.isActive());
    }
}
