package dto;

import domain.Specialization;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class RequestValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void clientNameMustNotBeNullOrBlank(String name) {
        // Given
        ClientRequest request = new ClientRequest(name, "+15551234567", null, null, null);

        // When
        var violations = validator.validate(request);

        // Then
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("name")));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void clientPhoneMustNotBeNullOrBlank(String phone) {
        // Given
        ClientRequest request = new ClientRequest("Client", phone, null, null, null);

        // When
        var violations = validator.validate(request);

        // Then
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("phone")));
    }

    @ParameterizedTest
    @CsvSource({"'',Toyota,Corolla", "VIN-1,'',Corolla", "VIN-1,Toyota,''"})
    void carTextFieldsMustNotBeBlank(String vin, String brand, String model) {
        // Given
        CarRequest request = new CarRequest(vin, brand, model, 2020, UUID.randomUUID());

        // When
        var violations = validator.validate(request);

        // Then
        assertFalse(violations.isEmpty());
    }

    @Test
    void carYearAndOwnerMustNotBeNull() {
        // Given
        CarRequest request = new CarRequest("VIN-1", "Toyota", "Corolla", null, null);

        // When
        var violations = validator.validate(request);

        // Then
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("year")));
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("ownerId")));
    }

    @Test
    void carYearMustMeetMinimum() {
        // Given
        CarRequest request = new CarRequest("VIN-1", "Toyota", "Corolla", 1885, UUID.randomUUID());

        // When / Then
        assertFalse(validator.validate(request).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void mechanicNameMustNotBeNullOrBlank(String name) {
        // Given
        MechanicRequest request = new MechanicRequest(name, Specialization.ENGINE);

        // When / Then
        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void mechanicSpecializationMustNotBeNull() {
        // Given
        MechanicRequest request = new MechanicRequest("Mechanic", null);

        // When / Then
        assertFalse(validator.validate(request).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void jobDescriptionMustNotBeNullOrBlank(String description) {
        // Given
        JobRequest request = new JobRequest(description, BigDecimal.ONE, BigDecimal.ONE);

        // When / Then
        assertFalse(validator.validate(request).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"-1,0,partsPrice", "0,-1,laborPrice"})
    void jobPricesMustNotBeNegative(String partsPrice, String laborPrice, String invalidField) {
        // Given
        JobRequest request = new JobRequest("Repair",
                new BigDecimal(partsPrice), new BigDecimal(laborPrice));

        // When
        var violations = validator.validate(request);

        // Then
        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals(invalidField)));
    }

    @ParameterizedTest
    @CsvSource({"parts", "labor"})
    void jobPricesMustNotBeNull(String missingPrice) {
        // Given
        JobRequest request = new JobRequest("Repair",
                "parts".equals(missingPrice) ? null : BigDecimal.ONE,
                "labor".equals(missingPrice) ? null : BigDecimal.ONE);

        // When / Then
        assertFalse(validator.validate(request).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void batchMustContainAtLeastOneJob(List<JobRequest> jobs) {
        // Given
        BatchJobsRequest request = new BatchJobsRequest(jobs);

        // When / Then
        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void batchValidationCascadesToEachJob() {
        // Given
        BatchJobsRequest request = new BatchJobsRequest(List.of(
                new JobRequest("Invalid", new BigDecimal("-1"), BigDecimal.ONE)));

        // When
        var violations = validator.validate(request);

        // Then
        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().contains("partsPrice")));
    }

    @Test
    void orderCarIdMustNotBeNull() {
        // Given
        OrderRequest request = new OrderRequest(null);

        // When / Then
        assertFalse(validator.validate(request).isEmpty());
    }

    @ParameterizedTest
    @NullSource
    void mechanicIdMustNotBeNull(UUID mechanicId) {
        // Given
        AssignMechanicRequest request = new AssignMechanicRequest(mechanicId);

        // When / Then
        assertFalse(validator.validate(request).isEmpty());
    }
}
