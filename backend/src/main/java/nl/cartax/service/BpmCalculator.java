package nl.cartax.service;

import nl.cartax.domain.FuelType;
import nl.cartax.domain.ParameterType;
import nl.cartax.domain.RuleType;
import nl.cartax.domain.TaxRule;
import nl.cartax.repository.TaxRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Computes Dutch BPM (one-time registration tax).
 * <p>
 * Sums the matching bracket amount across every active BPM rule (base curve +
 * diesel surcharge, etc.) for the vehicle's CO2 emissions.
 */
@Service
public class BpmCalculator {

    private final TaxRuleRepository taxRuleRepository;

    public BpmCalculator(TaxRuleRepository taxRuleRepository) {
        this.taxRuleRepository = taxRuleRepository;
    }

    @Transactional(readOnly = true)
    public Result calculate(BigDecimal co2, FuelType fuelType, LocalDate onDate) {
        List<TaxRule> rules = taxRuleRepository.findActiveRulesWithBrackets(RuleType.BPM.name(), onDate);
        if (rules.isEmpty()) {
            throw new IllegalStateException("No BPM rules configured for " + onDate);
        }
        BigDecimal total = BracketEvaluator.sumAcrossRules(rules, ParameterType.CO2, fuelType, co2);
        return new Result(Money.normalize(total));
    }

    public record Result(BigDecimal oneTimeAmount) {}
}
