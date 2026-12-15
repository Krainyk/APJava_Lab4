package service;

import domain.Car;
import domain.Client;
import domain.Job;
import domain.Mechanic;
import domain.OrderStatus;
import domain.RepairOrder;
import domain.Specialization;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import pricing.PriceCalculator;
import repository.RepairOrderRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("unit")
class RepairOrderServiceExtraTest {
    private RepairOrderRepository repository;
    private PriceCalculator calculator;
    private RepairOrderService service;

    @BeforeEach
    void setUp() {
        repository = mock(RepairOrderRepository.class);
        calculator = new PriceCalculator(BigDecimal.ZERO);
        service = new RepairOrderService(repository, calculator);
    }

    private String vin() {
        return "VIN-" + UUID.randomUUID().toString().substring(0, 12);
    }

    private Car car() {
        return new Car(vin(), "Audi", "RS6", 2020,
                new Client("Ivan", "+380501112233"));
    }

    private Job job() {
        return new Job("Job", BigDecimal.ONE, BigDecimal.ONE);
    }

    private RepairOrder stored() {
        RepairOrder order = new RepairOrder(car());
        when(repository.findById(order.getId())).thenReturn(Optional.of(order));
        return order;
    }

    @Test
    void shouldRejectNullRepository() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new RepairOrderService(null, calculator));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldRejectNullCalculator() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new RepairOrderService(repository, null));
        assertFalse(exception.getMessage().isBlank());
    }

    @Test
    void shouldCreateOrderAndSaveOnce() {
        RepairOrder order = service.createOrder(car());
        verify(repository, times(1)).save(order);
    }

    static Stream<org.junit.jupiter.params.provider.Arguments> unknownOperations() {
        return Stream.of(
                org.junit.jupiter.params.provider.Arguments.of("diagnose"),
                org.junit.jupiter.params.provider.Arguments.of("approve"),
                org.junit.jupiter.params.provider.Arguments.of("startWork"),
                org.junit.jupiter.params.provider.Arguments.of("completeJob"),
                org.junit.jupiter.params.provider.Arguments.of("complete"),
                org.junit.jupiter.params.provider.Arguments.of("cancel"),
                org.junit.jupiter.params.provider.Arguments.of("addJob"));
    }

    @ParameterizedTest
    @MethodSource("unknownOperations")
    void shouldRejectUnknownOrderForEveryOperation(String operation) {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            switch (operation) {
                case "diagnose" -> service.diagnose(id);
                case "approve" -> service.approve(id);
                case "startWork" -> service.startWork(id);
                case "completeJob" -> service.completeJob(id, job());
                case "complete" -> service.complete(id);
                case "cancel" -> service.cancel(id);
                case "addJob" -> service.addJob(id, job());
                default -> throw new AssertionError(operation);
            }
        });
        assertFalse(exception.getMessage().isBlank());
        verify(repository, never()).save(any());
    }

    @Test
    void shouldSaveAfterCancel() {
        RepairOrder order = stored();
        service.cancel(order.getId());
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        verify(repository).save(order);
    }

    @Test
    void shouldAllowAssigningMechanicAlreadyOnCurrentOrder() {
        RepairOrder order = stored();
        order.addJob(job());
        order.diagnose();
        order.approve();
        Mechanic mechanic = new Mechanic("Petro", Specialization.ENGINE);
        when(repository.findActiveByMechanic(mechanic)).thenReturn(List.of(order));
        service.assignMechanic(order.getId(), mechanic);
        assertSame(mechanic, order.getMechanic());
        verify(repository).save(order);
    }

    @Test
    void shouldAssignMechanicWhenActiveListIsEmpty() {
        RepairOrder order = stored();
        order.addJob(job());
        order.diagnose();
        order.approve();
        Mechanic mechanic = new Mechanic("Petro", Specialization.ENGINE);
        when(repository.findActiveByMechanic(mechanic)).thenReturn(List.of());
        service.assignMechanic(order.getId(), mechanic);
        verify(repository).save(order);
    }

    @Test
    void shouldCalculateFinalPriceWithRealCalculator() {
        RepairOrder order = stored();
        order.addJob(new Job("Job", new BigDecimal("10"), new BigDecimal("20")));
        assertEquals(0, service.getFinalPrice(order.getId()).compareTo(new BigDecimal("30.00")));
    }

    @Test
    void shouldDelegateFinalPriceToCalculator() {
        PriceCalculator mockedCalculator = mock(PriceCalculator.class);
        RepairOrderService mockedService = new RepairOrderService(repository, mockedCalculator);
        RepairOrder order = stored();
        when(mockedCalculator.calculateFinalPrice(order)).thenReturn(new BigDecimal("42.00"));
        BigDecimal result = mockedService.getFinalPrice(order.getId());
        assertEquals(0, result.compareTo(new BigDecimal("42.00")));
        verify(mockedCalculator).calculateFinalPrice(order);
    }
}
