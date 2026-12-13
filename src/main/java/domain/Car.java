package domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "cars")
public class Car {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "vin", nullable = false, unique = true)
    private String vinCode;

    @Column(name = "brand", nullable = false)
    private String brandAuto;

    @Column(name = "model", nullable = false)
    private String modelAuto;

    @Column(name = "year", nullable = false)
    private int yearAuto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Client owner;

    public Car(String vinCode, String brandAuto, String modelAuto, int yearAuto, Client owner) {
        this.id = UUID.randomUUID();
        if (vinCode == null || vinCode.isBlank()) {
            throw new IllegalArgumentException("VIN cannot be blank");
        }

        if (brandAuto == null || brandAuto.isBlank()) {
            throw new IllegalArgumentException("Car brand cannot be blank");
        }

        if (modelAuto == null || modelAuto.isBlank()) {
            throw new IllegalArgumentException("Car model cannot be blank");
        }

        int maxYear = java.time.Year.now().getValue() + 1;
        if (yearAuto < 1886 || yearAuto > maxYear) {
            throw new IllegalArgumentException("Car model year must be from 1886 to " + maxYear);
        }

        if (owner == null) {
            throw new IllegalArgumentException("Car must have an owner");
        }

        this.vinCode = vinCode.trim().toUpperCase(java.util.Locale.ROOT);
        this.brandAuto = brandAuto.trim();
        this.modelAuto = modelAuto.trim();
        this.yearAuto = yearAuto;
        this.owner = owner;
    }

    protected Car() {
    }

    public UUID getId() {
        return id;
    }

    public String getVinCode() {
        return vinCode;
    }

    public Client getOwner() {
        return owner;
    }

    public String getBrand() {
        return brandAuto;
    }

    public String getModel() {
        return modelAuto;
    }

    public int getYear() {
        return yearAuto;
    }

    @Override
    public String toString() {
        return brandAuto + " " + modelAuto + " (" + yearAuto + "), VIN: " + vinCode + " " + owner;
    }
}
