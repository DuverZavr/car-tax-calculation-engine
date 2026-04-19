package nl.cartax.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;

/**
 * A single piecewise-linear bracket of a tax rule.
 * <p>
 * For a parameter value {@code x} in [min_value, max_value):
 * <pre>amount(x) = fixed_amount + rate_per_unit * (x - min_value)</pre>
 */
@Entity
@Table(name = "tax_brackets")
public class TaxBracket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rule_id", nullable = false)
    private TaxRule rule;

    @Column(name = "parameter_type", nullable = false, length = 32)
    private String parameterType;

    @Column(name = "fuel_type", length = 16)
    private String fuelType;

    @Column(name = "min_value", nullable = false, precision = 12, scale = 3)
    private BigDecimal minValue;

    @Column(name = "max_value", precision = 12, scale = 3)
    private BigDecimal maxValue;

    @Column(name = "rate_per_unit", nullable = false, precision = 21, scale = 6)
    private BigDecimal ratePerUnit;

    @Column(name = "fixed_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal fixedAmount;

    public Long getId() { return id; }
    public TaxRule getRule() { return rule; }
    public String getParameterType() { return parameterType; }
    public String getFuelType() { return fuelType; }
    public BigDecimal getMinValue() { return minValue; }
    public BigDecimal getMaxValue() { return maxValue; }
    public BigDecimal getRatePerUnit() { return ratePerUnit; }
    public BigDecimal getFixedAmount() { return fixedAmount; }

    /** Return whether the given parameter value falls within this bracket. */
    public boolean contains(BigDecimal value) {
        if (value.compareTo(minValue) < 0) return false;
        return maxValue == null || value.compareTo(maxValue) < 0;
    }

    /** Evaluate the piecewise-linear amount at {@code value}, assuming it is inside the bracket. */
    public BigDecimal evaluate(BigDecimal value) {
        BigDecimal delta = value.subtract(minValue);
        return fixedAmount.add(ratePerUnit.multiply(delta));
    }
}
