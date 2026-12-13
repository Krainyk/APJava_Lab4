package service;

import domain.Car;
import domain.Job;
import domain.Mechanic;
import domain.OrderStatus;
import domain.RepairOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pricing.PriceCalculator;
import repository.MechanicRepository;
import repository.RepairOrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Service


public class RepairOrderService {
    public record JobRequest(String description, BigDecimal partsPrice, BigDecimal laborPrice) {
    }

    private final RepairOrderRepository repository;
    private final PriceCalculator calculator;
    private final MechanicRepository mechanicRepository;

    public RepairOrderService(RepairOrderRepository repository, PriceCalculator calculator) {
        this(repository, calculator, null);
    }

    @Autowired
    public RepairOrderService(RepairOrderRepository repository, PriceCalculator calculator,
                              MechanicRepository mechanicRepository) {
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }
        if (calculator == null) {
            throw new IllegalArgumentException("Price calculator cannot be null");
        }
        this.repository = repository;
        this.calculator = calculator;
        this.mechanicRepository = mechanicRepository;
    }


    @Transactional
    public RepairOrder createOrder(Car car) {
        RepairOrder order = new RepairOrder(car);
        repository.save(order);
        return order;
    }

    @Transactional(readOnly = true)
    public RepairOrder getOrder(UUID id) {
        return findOrder(id);
    }

    @Transactional(readOnly = true)
    public List<RepairOrder> getOrders(OrderStatus status) {
        return status == null ? repository.findAll() : repository.findAllByStatus(status);
    }

    @Transactional
    public void addJob(UUID orderId, Job job) {
        RepairOrder order = findOrder(orderId);
        order.addJob(job);
        saveChanged(order);
    }

    @Transactional
    public void addJobs(UUID orderId, List<JobRequest> requests) {
        if (requests == null) {
            throw new IllegalArgumentException("Job requests cannot be null");
        }
        List<Job> jobs = requests.stream()
                .map(request -> {
                    if (request == null) {
                        throw new IllegalArgumentException("Job request cannot be null");
                    }
                    return new Job(request.description(), request.partsPrice(), request.laborPrice());
                })
                .toList();
        addJobsToOrder(orderId, jobs);
    }

    @Transactional
    public void addJobs(UUID orderId, Collection<Job> jobs) {
        addJobsToOrder(orderId, jobs);
    }

    private void addJobsToOrder(UUID orderId, Collection<Job> jobs) {
        if (jobs == null || jobs.stream().anyMatch(java.util.Objects::isNull)) {
            throw new IllegalArgumentException("Jobs cannot be null");
        }
        RepairOrder order = findOrder(orderId);
        jobs.forEach(order::addJob);
        saveChanged(order);
    }

    @Transactional
    public void diagnose(UUID orderId) {
        RepairOrder order = findOrder(orderId);
        order.diagnose();
        saveChanged(order);
    }

    @Transactional
    public void approve(UUID orderId) {
        RepairOrder order = findOrder(orderId);
        order.approve();
        saveChanged(order);
    }

    @Transactional
    public void assignMechanic(UUID orderId, Mechanic mechanic) {
        RepairOrder order = findOrder(orderId);
        if (mechanic != null) {
            boolean busy = repository.findActiveByMechanic(mechanic).stream()
                    .anyMatch(activeOrder -> !activeOrder.getId().equals(order.getId()));
            if (busy) {
                throw new IllegalStateException("The mechanic is already assigned to another active order");
            }
        }
        order.assignMechanic(mechanic);
        saveChanged(order);
    }

    @Transactional
    public void assignMechanic(UUID orderId, UUID mechanicId) {
        if (mechanicRepository == null) {
            throw new IllegalStateException("Mechanic repository is not configured");
        }
        Mechanic mechanic = mechanicRepository.findById(mechanicId).orElseThrow(
                () -> new ResourceNotFoundException("Mechanic not found: " + mechanicId));
        assignMechanic(orderId, mechanic);
    }

    @Transactional
    public void startWork(UUID orderId) {
        RepairOrder order = findOrder(orderId);
        order.startWork();
        saveChanged(order);
    }

    @Transactional
    public void completeJob(UUID orderId, Job job) {
        RepairOrder order = findOrder(orderId);
        order.completeJob(job);
        saveChanged(order);
    }

    @Transactional
    public void completeJob(UUID orderId, UUID jobId) {
        RepairOrder order = findOrder(orderId);
        Job job = order.getJobs().stream()
                .filter(candidate -> candidate.getId().equals(jobId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("This job does not belong to this order"));
        order.completeJob(job);
        saveChanged(order);
    }

    @Transactional
    public void complete(UUID orderId) {
        RepairOrder order = findOrder(orderId);
        order.complete();
        saveChanged(order);
    }

    @Transactional
    public void completeOrder(UUID orderId) {
        RepairOrder order = findOrder(orderId);
        BigDecimal finalPrice = calculator.calculateFinalPrice(order);
        order.completeWith(finalPrice, LocalDateTime.now());
        saveChanged(order);
    }

    @Transactional
    public void cancel(UUID orderId) {
        RepairOrder order = findOrder(orderId);
        order.cancel();
        saveChanged(order);
    }

    @Transactional(readOnly = true)
    public BigDecimal getBasePrice(UUID orderId) {
        return findOrder(orderId).calculateBaseTotal();
    }

    @Transactional(readOnly = true)
    public BigDecimal getFinalPrice(UUID orderId) {
        return calculator.calculateFinalPrice(findOrder(orderId));
    }

    private RepairOrder findOrder(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }

    private void saveChanged(RepairOrder order) {
        repository.save(order);
    }
}
