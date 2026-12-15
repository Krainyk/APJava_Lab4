package mapper;

import domain.Car;
import domain.Client;
import domain.CorporateClient;
import domain.Job;
import domain.Mechanic;
import domain.OrderStatus;
import domain.RepairOrder;
import domain.Specialization;
import dto.CarRequest;
import dto.ClientRequest;
import dto.JobRequest;
import dto.MechanicRequest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class ApiMapperTest {
    private final ApiMapper mapper = new ApiMapper();

    @Test
    void mapsRegularClientRequestToDomain() {
        // Given
        ClientRequest request = new ClientRequest("Client", "+15551234567", null, null, null);

        // When
        Client result = mapper.toDomain(request);

        // Then
        assertEquals(Client.class, result.getClass());
        assertEquals("Client", result.getName());
        assertEquals("+15551234567", result.getPhone());
    }

    @Test
    void mapsCorporateClientRequestAndDefaultsMissingDiscounts() {
        // Given
        ClientRequest request = new ClientRequest("Client", "+15551234567", "Repair LLC",
                new BigDecimal("10"), null);

        // When
        Client result = mapper.toDomain(request);

        // Then
        assertInstanceOf(CorporateClient.class, result);
        assertEquals("Repair LLC", ((CorporateClient) result).getCompanyName());
        assertEquals(0, result.getPartsDiscountPercent().compareTo(new BigDecimal("10")));
        assertEquals(0, result.getLaborDiscountPercent().compareTo(BigDecimal.ZERO));
    }

    @Test
    void mapsClientResponse() {
        // Given
        Client client = new CorporateClient("Client", "+15551234567", "Repair LLC",
                new BigDecimal("5"), new BigDecimal("10"));

        // When
        var response = mapper.toResponse(client);

        // Then
        assertEquals(client.getId(), response.id());
        assertEquals("Repair LLC", response.companyName());
        assertEquals(0, response.partsDiscountPercent().compareTo(new BigDecimal("5")));
    }

    @Test
    void mapsCarRequestAndResponse() {
        // Given
        Client owner = new Client("Client", "+15551234567");
        Car car = mapper.toDomain(new CarRequest("VIN-1", "Toyota", "Corolla", 2020, owner.getId()), owner);

        // When
        var response = mapper.toResponse(car);

        // Then
        assertEquals("VIN-1", response.vin());
        assertEquals(owner.getId(), response.ownerId());
        assertEquals(2020, response.year());
    }

    @Test
    void mapsMechanicRequestAndResponse() {
        // Given
        Mechanic mechanic = mapper.toDomain(new MechanicRequest("Mechanic", Specialization.ENGINE));

        // When
        var response = mapper.toResponse(mechanic);

        // Then
        assertEquals(mechanic.getId(), response.id());
        assertEquals("Mechanic", response.name());
        assertEquals(Specialization.ENGINE, response.specialization());
    }

    @Test
    void mapsJobRequestAndResponse() {
        // Given
        Job job = mapper.toDomain(new JobRequest("Repair", new BigDecimal("50"), new BigDecimal("75")));

        // When
        var response = mapper.toResponse(job);

        // Then
        assertEquals("Repair", response.description());
        assertEquals(new BigDecimal("50"), response.partsPrice());
        assertEquals(new BigDecimal("75"), response.laborPrice());
        assertFalse(response.completed());
    }

    @Test
    void mapsOrderResponseIncludingOptionalMechanicAndPriceFields() {
        // Given
        Client owner = new Client("Client", "+15551234567");
        RepairOrder order = new RepairOrder(new Car("VIN-2", "Toyota", "Corolla", 2020, owner));
        order.addJob(new Job("Repair", new BigDecimal("100"), new BigDecimal("50")));

        // When
        var response = mapper.toResponse(order);

        // Then
        assertEquals(order.getId(), response.id());
        assertEquals("VIN-2", response.carVin());
        assertEquals(OrderStatus.CREATED, response.status());
        assertNull(response.mechanicId());
        assertEquals(1, response.jobs().size());
        assertEquals(new BigDecimal("150"), response.basePrice());
        assertNull(response.finalPrice());
        assertNull(response.completedAt());
    }
}
