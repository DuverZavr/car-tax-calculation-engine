package nl.cartax.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "province_surcharges")
public class ProvinceSurcharge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "province", nullable = false, length = 64)
    private String province;

    @Column(name = "percentage", nullable = false, precision = 9, scale = 4)
    private BigDecimal percentage;

    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    public Long getId() { return id; }
    public String getProvince() { return province; }
    public BigDecimal getPercentage() { return percentage; }
    public LocalDate getValidFrom() { return validFrom; }
    public LocalDate getValidTo() { return validTo; }
}
