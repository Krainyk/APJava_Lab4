package api;

import domain.OrderStatus;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import service.CarServiceRegistry;
import service.RepairOrderService;
import dto.AssignMechanicRequest;
import dto.BatchJobsRequest;
import dto.JobRequest;
import dto.OrderRequest;
import dto.OrderResponse;
import mapper.ApiMapper;
import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final CarServiceRegistry cars;
    private final RepairOrderService service;
    private final ApiMapper mapper;

    public OrderController(CarServiceRegistry cars, RepairOrderService service, ApiMapper mapper) {
        this.cars = cars;
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request) {
        OrderResponse response = mapper.toResponse(
                service.createOrder(cars.getCar(request.carId())));
        return ResponseEntity.created(URI.create("/api/orders/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable UUID id) {
        return mapper.toResponse(service.getOrder(id));
    }

    @GetMapping
    public List<OrderResponse> getAll(@RequestParam(required = false) OrderStatus status) {
        return service.getOrders(status).stream().map(mapper::toResponse).toList();
    }

    @PostMapping("/{id}/jobs")
    public ResponseEntity<OrderResponse> addJob(
            @PathVariable UUID id, @Valid @RequestBody JobRequest request) {
        service.addJob(id, mapper.toDomain(request));
        return ResponseEntity.created(URI.create("/api/orders/" + id)).body(orderResponse(id));
    }

    @PostMapping("/{id}/jobs/batch")
    public ResponseEntity<OrderResponse> addJobs(
            @PathVariable UUID id, @Valid @RequestBody BatchJobsRequest request) {
        service.addJobs(id, request.jobs().stream().map(mapper::toDomain).toList());
        return ResponseEntity.created(URI.create("/api/orders/" + id)).body(orderResponse(id));
    }

    @PostMapping("/{id}/jobs/{jobId}/complete")
    public OrderResponse completeJob(@PathVariable UUID id, @PathVariable UUID jobId) {
        service.completeJob(id, jobId);
        return orderResponse(id);
    }

    @PostMapping("/{id}/diagnose")
    public OrderResponse diagnose(@PathVariable UUID id) {
        service.diagnose(id);
        return orderResponse(id);
    }

    @PostMapping("/{id}/approve")
    public OrderResponse approve(@PathVariable UUID id) {
        service.approve(id);
        return orderResponse(id);
    }

    @PostMapping("/{id}/assign-mechanic")
    public OrderResponse assignMechanic(
            @PathVariable UUID id, @Valid @RequestBody AssignMechanicRequest request) {
        service.assignMechanic(id, request.mechanicId());
        return orderResponse(id);
    }

    @PostMapping("/{id}/start")
    public OrderResponse start(@PathVariable UUID id) {
        service.startWork(id);
        return orderResponse(id);
    }

    @PostMapping("/{id}/complete")
    public OrderResponse complete(@PathVariable UUID id) {
        service.completeOrder(id);
        return orderResponse(id);
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable UUID id) {
        service.cancel(id);
        return orderResponse(id);
    }

    private OrderResponse orderResponse(UUID id) {
        return mapper.toResponse(service.getOrder(id));
    }
}
