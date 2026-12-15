package api.error;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import service.ResourceNotFoundException;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class ApiExceptionHandlerTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void illegalArgumentMapsToBadRequest() {
        // Given / When
        ProblemDetail problem = handler.handleIllegalArgument(new IllegalArgumentException("Invalid input"));

        // Then
        assertEquals(400, problem.getStatus());
        assertEquals("Invalid input", problem.getDetail());
        assertEquals("Invalid request", problem.getTitle());
        assertTrue(((java.util.List<?>) problem.getProperties().get("errors")).isEmpty());
    }

    @Test
    void illegalStateMapsToConflict() {
        // Given / When
        ProblemDetail problem = handler.handleConflict(new IllegalStateException("Order cannot be approved"));

        // Then
        assertEquals(409, problem.getStatus());
        assertEquals("Resource state conflict", problem.getTitle());
        assertEquals("Order cannot be approved", problem.getDetail());
    }

    @Test
    void missingResourceMapsToNotFound() {
        // Given / When
        ProblemDetail problem = handler.handleNotFound(new ResourceNotFoundException("Order not found"));

        // Then
        assertEquals(404, problem.getStatus());
        assertEquals("Resource not found", problem.getTitle());
        assertEquals("Order not found", problem.getDetail());
    }

    @Test
    void unexpectedFailureUsesSafeDetailWithoutExceptionClassOrStackTrace() {
        // Given
        IllegalStateException failure = new IllegalStateException("sensitive internal failure");

        // When
        ProblemDetail problem = handler.handleUnexpected(failure);

        // Then
        assertEquals(500, problem.getStatus());
        assertEquals("An unexpected error occurred.", problem.getDetail());
        assertFalse(problem.getDetail().contains(failure.getClass().getName()));
        assertFalse(problem.getDetail().contains("at "));
        assertFalse(problem.getDetail().contains("sensitive internal failure"));
    }
}
