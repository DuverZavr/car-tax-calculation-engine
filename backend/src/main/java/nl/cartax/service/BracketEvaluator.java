package nl.cartax.service;

import nl.cartax.domain.FuelType;
import nl.cartax.domain.ParameterType;
import nl.cartax.domain.TaxBracket;
import nl.cartax.domain.TaxRule;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Stateless helper that evaluates the piecewise-linear function defined by a
 * rule's brackets at a given parameter value.
 * <p>
 * Keeping this separate from the domain + calculator services makes the rule-
 * evaluation arithmetic unit-testable in isolation.
 */
public final class BracketEvaluator {

    private BracketEvaluator() {}

    /**
     * Find the single bracket for {@code rule} that matches the given fuel + parameter value.
     */
    public static Optional<TaxBracket> findBracket(TaxRule rule,
                                                   ParameterType parameterType,
                                                   FuelType fuelType,
                                                   BigDecimal value) {
        for (TaxBracket b : rule.getBrackets()) {
            if (!parameterType.dbValue().equals(b.getParameterType())) continue;
            if (b.getFuelType() != null && !b.getFuelType().equalsIgnoreCase(fuelType.dbValue())) continue;
            if (b.contains(value)) return Optional.of(b);
        }
        return Optional.empty();
    }

    /**
     * Sum the evaluated bracket amount across every rule in {@code rules}.
     * Rules that don't have a matching bracket for the given inputs contribute zero.
     */
    public static BigDecimal sumAcrossRules(List<TaxRule> rules,
                                            ParameterType parameterType,
                                            FuelType fuelType,
                                            BigDecimal value) {
        BigDecimal total = Money.ZERO;
        for (TaxRule rule : rules) {
            Optional<TaxBracket> bracket = findBracket(rule, parameterType, fuelType, value);
            if (bracket.isPresent()) {
                total = total.add(bracket.get().evaluate(value));
            }
        }
        return Money.normalize(total);
    }
}
