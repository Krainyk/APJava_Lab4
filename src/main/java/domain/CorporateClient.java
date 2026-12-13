package domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("CORPORATE")
public class CorporateClient extends Client {
    @Column(name = "company_name")
    private String companyName;

    @Column(name = "parts_discount", precision = 5, scale = 2)
    private BigDecimal partsDiscountPercent;

    @Column(name = "labor_discount", precision = 5, scale = 2)
    private BigDecimal laborDiscountPercent;

    public CorporateClient(String name, String phone, String companyName,
                           BigDecimal partsDiscountPercent, BigDecimal laborDiscountPercent) {
        super(name, phone);

        if (companyName == null || companyName.isBlank()) {
            throw new IllegalArgumentException("Company name cannot be blank");
        }
        if (partsDiscountPercent == null
                || partsDiscountPercent.compareTo(BigDecimal.ZERO) < 0
                || partsDiscountPercent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Parts discount must be between 0 and 100 percent");
        }
        if (laborDiscountPercent == null
                || laborDiscountPercent.compareTo(BigDecimal.ZERO) < 0
                || laborDiscountPercent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Labor discount must be between 0 and 100 percent");
        }

        this.companyName = companyName;
        this.partsDiscountPercent = partsDiscountPercent;
        this.laborDiscountPercent = laborDiscountPercent;
    }

    protected CorporateClient() {
    }

    @Override
    public BigDecimal getPartsDiscountPercent() {
        return partsDiscountPercent;
    }

    @Override
    public BigDecimal getLaborDiscountPercent() {
        return laborDiscountPercent;
    }

    public String getCompanyName() {
        return companyName;
    }

    @Override
    public String toString() {
        return super.toString() + ", company: " + companyName;
    }
}