package e2e;

import app.AutoserviceApplication;
import io.restassured.response.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@Tag("e2e")
@Testcontainers
@SpringBootTest(classes = AutoserviceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AutoserviceE2ETest {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18-alpine")
            .withDatabaseName("autoservice")
            .withUsername("autoservice")
            .withPassword("autoservice");

    @LocalServerPort
    private int port;

    @Test
    void completesFullOrderLifecycleOverHttp() {
        // Given
        String clientId = registerClient();
        String carId = registerCar(clientId);
        String mechanicId = registerMechanic();
        String orderId = createOrder(carId);

        // When
        Response jobs = postJson("/api/orders/" + orderId + "/jobs/batch", """
                {"jobs":[
                  {"description":"Engine repair","partsPrice":500,"laborPrice":200},
                  {"description":"Oil change","partsPrice":100,"laborPrice":50}
                ]}
                """).then().statusCode(201).extract().response();
        String firstJobId = jobs.path("jobs[0].id");
        String secondJobId = jobs.path("jobs[1].id");
        post("/api/orders/" + orderId + "/diagnose").then().statusCode(200);
        post("/api/orders/" + orderId + "/approve").then().statusCode(200);
        postJson("/api/orders/" + orderId + "/assign-mechanic",
                "{\"mechanicId\":\"" + mechanicId + "\"}").then().statusCode(200);
        post("/api/orders/" + orderId + "/start").then().statusCode(200);
        post("/api/orders/" + orderId + "/jobs/" + firstJobId + "/complete").then().statusCode(200);
        post("/api/orders/" + orderId + "/jobs/" + secondJobId + "/complete").then().statusCode(200);
        Response completed = post("/api/orders/" + orderId + "/complete")
                .then().statusCode(200)
                .body("status", equalTo("COMPLETED"))
                .body("mechanicId", equalTo(mechanicId))
                .body("completedAt", notNullValue())
                .extract().response();

        // Then
        assertEquals(0, new BigDecimal(completed.path("finalPrice").toString())
                .compareTo(new BigDecimal("850.00")));
    }

    @Test
    void busyMechanicConflictLeavesBothOrdersUnchanged() {
        // Given
        String mechanicId = registerMechanic();
        String firstOrderId = createOrderWithJob(registerCar(registerClient()));
        String secondOrderId = createOrderWithJob(registerCar(registerClient()));
        post("/api/orders/" + firstOrderId + "/diagnose").then().statusCode(200);
        post("/api/orders/" + firstOrderId + "/approve").then().statusCode(200);
        postJson("/api/orders/" + firstOrderId + "/assign-mechanic",
                "{\"mechanicId\":\"" + mechanicId + "\"}").then().statusCode(200);
        post("/api/orders/" + secondOrderId + "/diagnose").then().statusCode(200);
        post("/api/orders/" + secondOrderId + "/approve").then().statusCode(200);

        // When
        postJson("/api/orders/" + secondOrderId + "/assign-mechanic",
                "{\"mechanicId\":\"" + mechanicId + "\"}")
                .then().statusCode(409)
                .body("title", equalTo("Resource state conflict"))
                .body("detail", not(containsString("stackTrace")));

        // Then
        get("/api/orders/" + firstOrderId).then()
                .statusCode(200)
                .body("status", equalTo("APPROVED"))
                .body("mechanicId", equalTo(mechanicId));
        get("/api/orders/" + secondOrderId).then()
                .statusCode(200)
                .body("status", equalTo("APPROVED"))
                .body("mechanicId", nullValue());
    }

    @Test
    void forbiddenTransitionReturnsConflictAndPreservesOrder() {
        // Given
        String orderId = createOrder(registerCar(registerClient()));

        // When
        post("/api/orders/" + orderId + "/start").then()
                .statusCode(409)
                .body("title", equalTo("Resource state conflict"));

        // Then
        get("/api/orders/" + orderId).then()
                .statusCode(200)
                .body("status", equalTo("CREATED"));
    }

    @Test
    void validationFailureReturnsBadRequestWithErrors() {
        // Given / When
        postJson("/api/clients", "{\"name\":\" \",\"phone\":\"\"}")
                .then()
                .statusCode(400)
                .body("errors", not(empty()));
    }

    @Test
    void unknownOrderReturnsNotFoundWithoutProblemTrace() {
        // Given
        String missingId = UUID.randomUUID().toString();

        // When / Then
        get("/api/orders/" + missingId).then()
                .statusCode(404)
                .body("title", equalTo("Resource not found"))
                .body("detail", not(containsString("ResourceNotFoundException")))
                .body("stackTrace", nullValue());
    }

    @Test
    void duplicateVinReturnsConflict() {
        // Given
        String clientId = registerClient();
        String vin = uniqueVin();
        String body = carBody(clientId, vin);
        postJson("/api/cars", body).then().statusCode(201);

        // When / Then
        postJson("/api/cars", body).then()
                .statusCode(409)
                .body("title", equalTo("Resource state conflict"));
    }

    @Test
    void orderStatusFilterReturnsOnlyMatchingOrders() {
        // Given
        String orderId = createOrder(registerCar(registerClient()));

        // When / Then
        get("/api/orders?status=CREATED").then()
                .statusCode(200)
                .body("status", everyItem(equalTo("CREATED")))
                .body("id", hasItem(orderId));
    }

    @Test
    void invalidJobInBatchAddsNoJobs() {
        // Given
        String orderId = createOrder(registerCar(registerClient()));

        // When
        postJson("/api/orders/" + orderId + "/jobs/batch", """
                {"jobs":[
                  {"description":"Valid job","partsPrice":10,"laborPrice":10},
                  {"description":"Invalid job","partsPrice":-1,"laborPrice":10}
                ]}
                """).then()
                .statusCode(400)
                .body("errors", not(empty()));

        // Then
        get("/api/orders/" + orderId).then()
                .statusCode(200)
                .body("jobs", empty());
    }

    private String registerClient() {
        return postJson("/api/clients", """
                {"name":"Client %s","phone":"+15551234567"}
                """.formatted(UUID.randomUUID()))
                .then().statusCode(201).extract().path("id");
    }

    private String registerCar(String clientId) {
        return postJson("/api/cars", carBody(clientId, uniqueVin()))
                .then().statusCode(201).extract().path("id");
    }

    private String registerMechanic() {
        return postJson("/api/mechanics", """
                {"name":"Mechanic %s","specialization":"ENGINE"}
                """.formatted(UUID.randomUUID()))
                .then().statusCode(201).extract().path("id");
    }

    private String createOrder(String carId) {
        return postJson("/api/orders", "{\"carId\":\"" + carId + "\"}")
                .then().statusCode(201).extract().path("id");
    }

    private String createOrderWithJob(String carId) {
        String orderId = createOrder(carId);
        postJson("/api/orders/" + orderId + "/jobs/batch", """
                {"jobs":[{"description":"Repair","partsPrice":500,"laborPrice":200}]}
                """).then().statusCode(201);
        return orderId;
    }

    private String carBody(String clientId, String vin) {
        return """
                {"vin":"%s","brand":"Toyota","model":"Corolla","year":2020,"ownerId":"%s"}
                """.formatted(vin, clientId);
    }

    private String uniqueVin() {
        return "E2E-" + UUID.randomUUID();
    }

    private io.restassured.specification.RequestSpecification request() {
        return given().port(port).contentType("application/json");
    }

    private Response post(String path) {
        return request().post(path);
    }

    private Response postJson(String path, String body) {
        return request().body(body).post(path);
    }

    private Response get(String path) {
        return request().get(path);
    }
}
