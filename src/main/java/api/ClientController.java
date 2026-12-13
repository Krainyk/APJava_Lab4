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
import dto.ClientRequest;
import dto.ClientResponse;
import mapper.ApiMapper;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private final CarServiceRegistry registry;
    private final ApiMapper mapper;

    public ClientController(CarServiceRegistry registry, ApiMapper mapper) {
        this.registry = registry;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<ClientResponse> create(@Valid @RequestBody ClientRequest request) {
        ClientResponse response = mapper.toResponse(registry.registerClient(mapper.toDomain(request)));
        return ResponseEntity.created(URI.create("/api/clients/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public ClientResponse get(@PathVariable UUID id) {
        return mapper.toResponse(registry.getClient(id));
    }
}
