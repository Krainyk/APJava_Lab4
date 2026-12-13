package api;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import service.MechanicService;
import dto.MechanicRequest;
import dto.MechanicResponse;
import mapper.ApiMapper;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/mechanics")
public class MechanicController {
    private final MechanicService service;
    private final ApiMapper mapper;

    public MechanicController(MechanicService service, ApiMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<MechanicResponse> create(@Valid @RequestBody MechanicRequest request) {
        MechanicResponse response = mapper.toResponse(
                service.registerMechanic(mapper.toDomain(request)));
        return ResponseEntity.created(URI.create("/api/mechanics/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public MechanicResponse get(@PathVariable UUID id) {
        return mapper.toResponse(service.getMechanic(id));
    }
}
