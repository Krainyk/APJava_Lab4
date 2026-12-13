package app;

import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AssignableTypeFilter;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CarServiceDemoTest {
    @Test
    void shouldNotExposeConsoleDemoRunner() {
        ClassPathScanningCandidateComponentProvider scanner =
                new ClassPathScanningCandidateComponentProvider(true);
        scanner.addIncludeFilter(new AssignableTypeFilter(CommandLineRunner.class));
        assertTrue(scanner.findCandidateComponents("app").isEmpty());
    }
}
