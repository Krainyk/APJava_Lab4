package domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "jobs")
public class Job {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "parts_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal partsPrice;

    @Column(name = "labor_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal jobPrice;

    @Column(name = "completed", nullable = false)
    private boolean completed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private RepairOrder order;

    public Job(String description, BigDecimal partsPrice, BigDecimal jobPrice) {
        this.id = UUID.randomUUID();
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be blank");
        }

        if (partsPrice == null || partsPrice.signum() < 0) {
            throw new IllegalArgumentException("Parts price cannot be negative");
        }

        if (jobPrice == null || jobPrice.signum() < 0) {
            throw new IllegalArgumentException("Labor price cannot be negative");
        }
        this.description = description;
        this.partsPrice = partsPrice;
        this.jobPrice = jobPrice;
    }

    protected Job() {
    }

    public UUID getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    void setOrder(RepairOrder order) {
        this.order = order;
    }

    public void markCompleted() {
        if (completed) {
            throw new IllegalStateException("Job is already marked as completed");
        }
        completed = true;
    }

    public boolean isCompleted() {
        return completed;
    }

    public BigDecimal getPartsPrice() {
        return partsPrice;
    }

    public BigDecimal getJobPrice() {
        return jobPrice;
    }

    public BigDecimal totalCost() {
        return partsPrice.add(jobPrice);
    }

    @Override
    public String toString() {
        return description + " (" + totalCost() + ", " + (completed ? "completed" : "not completed") + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Job other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
