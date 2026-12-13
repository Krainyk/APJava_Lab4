package domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "mechanics")
public class Mechanic {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "specialization", nullable = false)
    private Specialization specialization;

    public Mechanic(String name, Specialization specialization) {
        this.id = UUID.randomUUID();
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Mechanic name cannot be blank");
        }
        if (specialization == null) {
            throw new IllegalArgumentException("Mechanic specialization cannot be blank");
        }

        this.name = name;
        this.specialization = specialization;
    }

    protected Mechanic() {
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Specialization getSpecialization() {
        return specialization;
    }

    @Override
    public String toString() {
        return name + " (" + specialization + ")";
    }
}
