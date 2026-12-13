package app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"app", "domain", "pricing", "repository", "service", "api", "dto", "mapper"})
@EnableJpaRepositories(basePackages = "repository")
@EntityScan(basePackages = "domain")
public class AutoserviceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AutoserviceApplication.class, args);
    }
}