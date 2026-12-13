package domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "clients")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "dtype")
@jakarta.persistence.DiscriminatorValue("REGULAR")
public class Client {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "phone", nullable = false)
    private String phone;

    public Client(String name, String phone) {
        this.id = UUID.randomUUID();
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Client name cannot be blank");
        }

        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Client phone cannot be blank");
        }
        this.name = name;
        this.phone = phone;
    }

    protected Client() {
    }

    public BigDecimal getPartsDiscountPercent() {
        return BigDecimal.ZERO;
    }

    public BigDecimal getLaborDiscountPercent() {
        return BigDecimal.ZERO;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return name + " (" +  phone + ")";
    }
}
