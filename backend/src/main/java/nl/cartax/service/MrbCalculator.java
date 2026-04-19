package nl.cartax.service;

import nl.cartax.domain.FuelType;
import nl.cartax.domain.ParameterType;
import nl.cartax.domain.ProvinceSurcharge;
import nl.cartax.domain.RuleType;
import nl.cartax.domain.TaxRule;
import nl.cartax.repository.ProvinceSurchargeRepository;
import nl.cartax.repository.TaxRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Computes Dutch MRB (Motorrijtuigenbelasting).
 * <pre>
 *   quarterly_base = Σ bracket_amount(weight, fuel) over active MRB rules
 *   annual_base    = 4 × quarterly_base
 *   annual_total   = annual_base × (1 + opcenten / 100)
 * </pre>
 */
@Service
public class MrbCalculator {

    private static final BigDecimal QUARTERS_PER_YEAR = new BigDecimal("4");
    private static final BigDecimal ONE_HUNDRED       = new BigDecimal("100");

    private final TaxRuleRepository taxRuleRepository;
    private final ProvinceSurchargeRepository provinceSurchargeRepository;

    public MrbCalculator(TaxRuleRepository taxRuleRepository,
                         ProvinceSurchargeRepository provinceSurchargeRepository) {
        this.taxRuleRepository = taxRuleRepository;
        this.provinceSurchargeRepository = provinceSurchargeRepository;
    }

    @Transactional(readOnly = true)
    public Result calculate(BigDecimal weightKg,
                            FuelType fuelType,
                            String province,
                            LocalDate onDate) {

        List<TaxRule> rules = taxRuleRepository.findActiveRulesWithBrackets(RuleType.MRB.name(), onDate);
        if (rules.isEmpty()) {
            throw new IllegalStateException("No MRB rules configured for " + onDate);
        }

        BigDecimal quarterly = BracketEvaluator.sumAcrossRules(rules, ParameterType.WEIGHT, fuelType, weightKg);
        BigDecimal annualBase = Money.normalize(quarterly.multiply(QUARTERS_PER_YEAR));

        ProvinceSurcharge surcharge = provinceSurchargeRepository.findActive(province, onDate)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No provincial surcharge configured for province: " + province));

        BigDecimal multiplier = BigDecimal.ONE.add(
                surcharge.getPercentage().divide(ONE_HUNDRED, Money.WORKING));

        BigDecimal annualTotal = Money.normalize(annualBase.multiply(multiplier, Money.WORKING));

        return new Result(quarterly, annualBase, surcharge.getPercentage(), annualTotal);
    }

    public record Result(
            BigDecimal quarterlyBase,
            BigDecimal annualBase,
            BigDecimal opcentenPercentage,
            BigDecimal annualTotal
    ) {}
}
