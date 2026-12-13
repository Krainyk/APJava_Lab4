package api;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import service.CarServiceRegistry;
import dto.CarRequest;
import dto.CarResponse;
import mapper.ApiMapper;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/cars")
public class CarController {
    private final CarServiceRegistry registry;
    private final ApiMapper mapper;

    public CarController(CarServiceRegistry registry, ApiMapper mapper) {
        this.registry = registry;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<CarResponse> create(@Valid @RequestBody CarRequest request) {
        CarResponse response = mapper.toResponse(registry.registerCar(
                mapper.toDomain(request, registry.getClient(request.ownerId()))));
        return ResponseEntity.created(URI.create("/api/cars/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public CarResponse get(@PathVariable UUID id) {
        return mapper.toResponse(registry.getCar(id));
    }
}
