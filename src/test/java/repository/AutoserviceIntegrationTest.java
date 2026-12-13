package repository;

import domain.Car;
import domain.Client;
import domain.Job;
import domain.Mechanic;
import domain.OrderStatus;
import domain.RepairOrder;
import domain.Specialization;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import service.CarServiceRegistry;
import service.RepairOrderService;
import service.RepairOrderService.JobRequest;
import app.AutoserviceApplication;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {AutoserviceApplication.class})
@Testcontainers
@ActiveProfiles("test")
class AutoserviceIntegrationTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18-alpine")
            .withDatabaseName("autoservice")
            .withUsername("autoservice")
            .withPassword("autoservice");

    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private CarRepository carRepository;
    @Autowired
    private MechanicRepository mechanicRepository;
    @Autowired
    private RepairOrderRepository repairOrderRepository;
    @Autowired
    private RepairOrderService repairOrderService;
    @Autowired
    private CarServiceRegistry registry;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Car createCar(String vin) {
        Client client = clientRepository.save(new Client("Ivan", "+380501112233"));
        return carRepository.save(new Car(vin, "Toyota", "Corolla", 2020, client));
    }

    @Test
    void orderSavedWithJobsLoadedBack() {
        RepairOrder order = repairOrderService.createOrder(createCar("INT-VIN-1"));
        repairOrderService.addJobs(order.getId(), List.of(
                new JobRequest("Engine", new BigDecimal("500"), new BigDecimal("200")),
                new JobRequest("Oil", new BigDecimal("100"), new BigDecimal("50"))));

        RepairOrder loaded = repairOrderService.getOrder(order.getId());
        assertEquals(OrderStatus.CREATED, loaded.getStatus());
        assertEquals(2, loaded.getJobs().size());
    }

    @Test
    void completeOrderStoresStatusPriceAndTime() {
        RepairOrder order = repairOrderService.createOrder(createCar("INT-VIN-2"));
        repairOrderService.addJob(order.getId(), new Job("Repair", new BigDecimal("500"), new BigDecimal("200")));
        repairOrderService.diagnose(order.getId());
        repairOrderService.approve(order.getId());
        Mechanic mechanic = mechanicRepository.save(new Mechanic("Petro", Specialization.ENGINE));
        repairOrderService.assignMechanic(order.getId(), mechanic);
        repairOrderService.startWork(order.getId());
        repairOrderService.completeJob(order.getId(), repairOrderService.getOrder(order.getId()).getJobs().get(0));
        repairOrderService.completeOrder(order.getId());

        RepairOrder loaded = repairOrderService.getOrder(order.getId());
        assertEquals(OrderStatus.COMPLETED, loaded.getStatus());
        assertNotNull(loaded.getFinalPrice());
        assertNotNull(loaded.getCompletedAt());
    }

    @Test
    void completeUnfinishedJobsThrowsAndDatabaseUnchanged() {
        RepairOrder order = repairOrderService.createOrder(createCar("INT-VIN-3"));
        repairOrderService.addJob(order.getId(), new Job("Repair", BigDecimal.ONE, BigDecimal.ONE));
        repairOrderService.diagnose(order.getId());
        repairOrderService.approve(order.getId());
        Mechanic mechanic = mechanicRepository.save(new Mechanic("Petro", Specialization.ENGINE));
        repairOrderService.assignMechanic(order.getId(), mechanic);
        repairOrderService.startWork(order.getId());

        assertThrows(IllegalStateException.class, () -> repairOrderService.completeOrder(order.getId()));
        RepairOrder loaded = repairOrderService.getOrder(order.getId());
        assertEquals(OrderStatus.IN_PROGRESS, loaded.getStatus());
        assertNull(loaded.getFinalPrice());
    }

    @Test
    void invalidJobBatchSavesNoJobs() {
        RepairOrder order = repairOrderService.createOrder(createCar("INT-VIN-4"));
        assertThrows(IllegalArgumentException.class, () -> repairOrderService.addJobs(order.getId(), List.of(
                new JobRequest("Valid", BigDecimal.ONE, BigDecimal.ONE),
                new JobRequest("Invalid", new BigDecimal("-1"), BigDecimal.ONE))));

        assertTrue(repairOrderService.getOrder(order.getId()).getJobs().isEmpty());
    }

    @Test
    void duplicateVinRejectedByRegistry() {
        Client client = clientRepository.save(new Client("Ivan", "+380501112233"));
        Car first = registry.registerCar(new Car("INT-DUPLICATE", "Toyota", "Corolla", 2020, client));
        assertNotNull(first);

        assertThrows(IllegalStateException.class, () ->
                registry.registerCar(new Car("  int-duplicate  ", "Honda", "Civic", 2021, client)));
    }

    @Test
    void findActiveByMechanicReturnsOnlyActiveOrders() {
        Car car = createCar("INT-VIN-6");
        Mechanic mechanic = mechanicRepository.save(new Mechanic("Petro", Specialization.ENGINE));

        RepairOrder active = repairOrderService.createOrder(car);
        repairOrderService.addJob(active.getId(), new Job("Repair", BigDecimal.ONE, BigDecimal.ONE));
        repairOrderService.diagnose(active.getId());
        repairOrderService.approve(active.getId());
        repairOrderService.assignMechanic(active.getId(), mechanic);

        Car otherCar = createCar("INT-VIN-7");
        RepairOrder done = repairOrderService.createOrder(otherCar);
        repairOrderService.addJob(done.getId(), new Job("Repair", BigDecimal.ONE, BigDecimal.ONE));
        repairOrderService.diagnose(done.getId());
        repairOrderService.approve(done.getId());
        repairOrderService.cancel(done.getId());

        List<RepairOrder> result = repairOrderRepository.findActiveByMechanic(mechanic);
        assertEquals(1, result.size());
        assertEquals(active.getId(), result.get(0).getId());
    }

    @Test
    void flywaySchemaIsValid() {
        Integer tables = jdbcTemplate.queryForObject(
                "select count(*) from information_schema.tables where table_schema = 'public'",
                Integer.class);
        assertNotNull(tables);
        assertTrue(tables >= 5);
    }

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("delete from jobs");
        jdbcTemplate.execute("delete from repair_orders");
        jdbcTemplate.execute("delete from cars");
        jdbcTemplate.execute("delete from mechanics");
        jdbcTemplate.execute("delete from clients");
    }
}
