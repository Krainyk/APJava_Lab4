package integration;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import repository.CarRepository;
import repository.ClientRepository;
import repository.MechanicRepository;
import repository.RepairOrderRepository;
import service.CarServiceRegistry;
import service.RepairOrderService;

abstract class IntegrationTestBase {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18-alpine")
            .withDatabaseName("autoservice")
            .withUsername("autoservice")
            .withPassword("autoservice");

    @Autowired
    protected ClientRepository clientRepository;
    @Autowired
    protected CarRepository carRepository;
    @Autowired
    protected MechanicRepository mechanicRepository;
    @Autowired
    protected RepairOrderRepository repairOrderRepository;
    @Autowired
    protected RepairOrderService repairOrderService;
    @Autowired
    protected CarServiceRegistry registry;
    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("delete from jobs");
        jdbcTemplate.execute("delete from repair_orders");
        jdbcTemplate.execute("delete from cars");
        jdbcTemplate.execute("delete from mechanics");
        jdbcTemplate.execute("delete from clients");
    }
}
