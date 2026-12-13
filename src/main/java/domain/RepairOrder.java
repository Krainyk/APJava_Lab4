package domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "repair_orders")
public class RepairOrder {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Job> jobs = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mechanic_id")
    private Mechanic mechanic;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status = OrderStatus.CREATED;

    @Column(name = "final_price", precision = 12, scale = 2)
    private BigDecimal finalPrice;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public RepairOrder(Car car) {
        this.id = UUID.randomUUID();
        if (car == null) {
            throw new IllegalArgumentException("Order must belong to a car");
        }
        this.car = car;
    }

    protected RepairOrder() {
    }

    public void addJob(Job job) {
        if  (job == null) {
            throw new IllegalArgumentException("Job cannot be null");
        }

        if (status == OrderStatus.COMPLETED ||  status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Completed or cancelled order cannot be modified");
        }
        jobs.add(job);
        job.setOrder(this);
    }

    public BigDecimal calculateBaseTotal() {
        return jobs.stream()
                .map(Job::totalCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void diagnose() {
        if (status != OrderStatus.CREATED) {
            throw new IllegalStateException("Diagnostics can only start for a newly created order");
        }
        status = OrderStatus.DIAGNOSTICS;
    }

    public void approve() {
        if (status != OrderStatus.DIAGNOSTICS) {
            throw new IllegalStateException("Only an order after diagnostics can be approved");
        }

        if (jobs.isEmpty()) {
            throw new IllegalStateException("The job list must contain at least one job");
        }
        status = OrderStatus.APPROVED;
    }

    public void assignMechanic(Mechanic mechanic) {
        if (mechanic == null) {
            throw new IllegalArgumentException("A mechanic cannot be assigned when absent");
        }

        if (status != OrderStatus.APPROVED) {
            throw new IllegalStateException("The order status must be approved to assign a mechanic");
        }
        this.mechanic = mechanic;
    }

    public void startWork() {
        if (status != OrderStatus.APPROVED) {
            throw new IllegalStateException("Work can only start for an approved order");
        }

        if (mechanic == null) {
            throw new IllegalStateException("A mechanic must be assigned to start work");
        }
        status = OrderStatus.IN_PROGRESS;
    }

    public void completeJob(Job job) {
        if (job == null) {
            throw new IllegalArgumentException("Job cannot be null");
        }
        if (status != OrderStatus.IN_PROGRESS) {
            throw new IllegalStateException("Jobs can only be completed for an order in progress");
        }
        Job own = jobs.stream()
                .filter(j -> j.equals(job))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("This job does not belong to this order"));
        own.markCompleted();
    }

    public void complete() {
        if (status != OrderStatus.IN_PROGRESS) {
            throw new IllegalStateException("Status must be in progress");
        }

        boolean allCompleted = jobs.stream().allMatch(Job::isCompleted);
        if (!allCompleted) {
            throw new IllegalStateException("Not all jobs are completed");
        }
        status = OrderStatus.COMPLETED;
    }

    public void completeWith(BigDecimal price, LocalDateTime when) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Final price cannot be negative");
        }
        if (when == null) {
            throw new IllegalArgumentException("Completion time cannot be null");
        }
        complete();
        finalPrice = price;
        completedAt = when;
    }

    public void cancel() {
        if (status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED) {
            throw new IllegalStateException("A completed or cancelled order cannot be cancelled");
        }
        status = OrderStatus.CANCELLED;
    }


    public OrderStatus getStatus() {
        return status;
    }

    public Mechanic getMechanic() {
        return mechanic;
    }

    public boolean isActive() {
        return status != OrderStatus.COMPLETED && status != OrderStatus.CANCELLED;
    }

    public Car getCar() {
        return car;
    }

    public List<Job> getJobs() {
        return List.copyOf(jobs);
    }

    public UUID getId() {
        return id;
    }

    public BigDecimal getFinalPrice() {
        return finalPrice;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
