package integration;

import app.AutoserviceApplication;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import domain.OrderStatus;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Tag("integration")
@AutoConfigureMockMvc
@SpringBootTest(classes = AutoserviceApplication.class)
@Testcontainers
@ActiveProfiles("test")
class OrderApiIntegrationTest extends IntegrationTestBase {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void successfulRequestsReachControllerServiceAndDatabase() throws Exception {
        // Given
        String ownerId = createClient();
        String vin = ("WEB-" + UUID.randomUUID()).toUpperCase(Locale.ROOT);
        String carId = createCar(ownerId, vin);

        // When
        MvcResult orderResponse = mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content("{\"carId\":\"" + carId + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CREATED"))
                .andReturn();
        String orderId = json(orderResponse).get("id").asText();
        MvcResult jobsResponse = mockMvc.perform(post("/api/orders/" + orderId + "/jobs/batch")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"jobs":[
                                  {"description":"Engine repair","partsPrice":500,"laborPrice":200}
                                ]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.jobs.length()").value(1))
                .andExpect(jsonPath("$.jobs[0].description").value("Engine repair"))
                .andReturn();

        // Then
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from cars where vin = ?", Integer.class, vin));
        assertEquals(OrderStatus.CREATED, repairOrderRepository.findById(UUID.fromString(orderId))
                .orElseThrow().getStatus());
        assertEquals(1, repairOrderRepository.findById(UUID.fromString(orderId))
                .orElseThrow().getJobs().size());
        assertEquals(orderId, json(jobsResponse).get("id").asText());
    }

    @Test
    void approvingEmptyOrderReturnsConflictWithoutChangingDatabaseState() throws Exception {
        // Given
        String orderId = createOrder();
        mockMvc.perform(post("/api/orders/" + orderId + "/diagnose"))
                .andExpect(status().isOk());

        // When
        mockMvc.perform(post("/api/orders/" + orderId + "/approve"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Resource state conflict"))
                .andExpect(jsonPath("$.detail").exists());

        // Then
        assertEquals(OrderStatus.DIAGNOSTICS, repairOrderRepository.findById(UUID.fromString(orderId))
                .orElseThrow().getStatus());
        assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from jobs where order_id = ?", Integer.class, UUID.fromString(orderId)));
    }

    @Test
    void duplicateVinReturnsConflictAndDoesNotInsertCar() throws Exception {
        // Given
        String ownerId = createClient();
        String vin = ("DUP-" + UUID.randomUUID()).toUpperCase(Locale.ROOT);
        createCar(ownerId, vin);

        // When
        mockMvc.perform(post("/api/cars")
                        .contentType(APPLICATION_JSON)
                        .content(carBody(vin, ownerId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").exists());

        // Then
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from cars where vin = ?", Integer.class, vin));
    }

    @Test
    void invalidBodyReturnsBadRequestWithValidationErrorsAndNoClientInsert() throws Exception {
        // Given
        int clientsBefore = jdbcTemplate.queryForObject("select count(*) from clients", Integer.class);

        // When
        mockMvc.perform(post("/api/clients")
                        .contentType(APPLICATION_JSON)
                        .content("{\"name\":\" \",\"phone\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors.length()").value(org.hamcrest.Matchers.greaterThan(0)));

        // Then
        assertEquals(clientsBefore,
                jdbcTemplate.queryForObject("select count(*) from clients", Integer.class));
    }

    @Test
    void unknownOrderReturnsNotFoundWithoutLeakingExceptionDetails() throws Exception {
        // Given
        UUID missingId = UUID.randomUUID();

        // When
        MvcResult result = mockMvc.perform(get("/api/orders/" + missingId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"))
                .andReturn();

        // Then
        String problem = result.getResponse().getContentAsString();
        assertFalse(problem.contains("stackTrace"));
        assertFalse(problem.contains("java.lang."));
        assertFalse(problem.contains("ResourceNotFoundException"));
    }

    private String createClient() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/clients")
                        .contentType(APPLICATION_JSON)
                        .content("{\"name\":\"Integration Client\",\"phone\":\"+15550000000\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return json(result).get("id").asText();
    }

    private String createCar(String ownerId, String vin) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/cars")
                        .contentType(APPLICATION_JSON)
                        .content(carBody(vin, ownerId)))
                .andExpect(status().isCreated())
                .andReturn();
        return json(result).get("id").asText();
    }

    private String createOrder() throws Exception {
        String ownerId = createClient();
        String carId = createCar(ownerId, "ORDER-" + UUID.randomUUID());
        MvcResult result = mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content("{\"carId\":\"" + carId + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return json(result).get("id").asText();
    }

    private String carBody(String vin, String ownerId) {
        return """
                {"vin":"%s","brand":"Toyota","model":"Corolla","year":2020,"ownerId":"%s"}
                """.formatted(vin, ownerId);
    }

    private JsonNode json(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }
}
