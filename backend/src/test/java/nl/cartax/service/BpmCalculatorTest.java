package nl.cartax.service;

import nl.cartax.domain.FuelType;
import nl.cartax.domain.ParameterType;
import nl.cartax.domain.TaxBracket;
import nl.cartax.domain.TaxRule;
import nl.cartax.repository.TaxRuleRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BpmCalculatorTest {

    private static final LocalDate ON_DATE = LocalDate.of(2024, 6, 1);

    @Test
    void sumsBaseCurveAndDieselSurcharge() {
        TaxRuleRepository rules = mock(TaxRuleRepository.class);

        TaxRule base = buildRule(
                bracket(ParameterType.CO2, FuelType.DIESEL, "102", "143", "148.050000", "1678.3000")
        );
        TaxRule dieselSurcharge = buildRule(
                bracket(ParameterType.CO2, FuelType.DIESEL, "70", null, "104.590000", "0")
        );
        when(rules.findActiveRulesWithBrackets(eq("BPM"), any()))
                .thenReturn(List.of(base, dieselSurcharge));

        BpmCalculator calc = new BpmCalculator(rules);
        BpmCalculator.Result result = calc.calculate(new BigDecimal("120"), FuelType.DIESEL, ON_DATE);

        // base = 1678.30 + 148.05 * (120-102) = 1678.30 + 2664.90 = 4343.20
        // surcharge = 0 + 104.59 * (120-70) = 5229.50
        // total = 9572.70
        assertThat(result.oneTimeAmount()).isEqualByComparingTo("9572.7000");
    }

    @Test
    void electricIsExempt() {
        TaxRuleRepository rules = mock(TaxRuleRepository.class);
        TaxRule electric = buildRule(
                bracket(ParameterType.CO2, FuelType.ELECTRIC, "0", null, "0", "0")
        );
        when(rules.findActiveRulesWithBrackets(eq("BPM"), any())).thenReturn(List.of(electric));

        BpmCalculator calc = new BpmCalculator(rules);
        BpmCalculator.Result result = calc.calculate(BigDecimal.ZERO, FuelType.ELECTRIC, ON_DATE);

        assertThat(result.oneTimeAmount()).isEqualByComparingTo("0");
    }

    // ---- helpers -------------------------------------------------------

    private static TaxBracket bracket(ParameterType p, FuelType f, String min, String max,
                                      String rate, String fixed) {
        TaxBracket b = new TaxBracket();
        setField(b, "parameterType", p.dbValue());
        setField(b, "fuelType",      f.dbValue());
        setField(b, "minValue",      new BigDecimal(min));
        setField(b, "maxValue",      max == null ? null : new BigDecimal(max));
        setField(b, "ratePerUnit",   new BigDecimal(rate));
        setField(b, "fixedAmount",   new BigDecimal(fixed));
        return b;
    }

    private static TaxRule buildRule(TaxBracket... brackets) {
        TaxRule r = new TaxRule();
        setField(r, "brackets", List.of(brackets));
        return r;
    }

    private static void setField(Object target, String name, Object value) {
        try {
            Field f = findField(target.getClass(), name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        Class<?> c = cls;
        while (c != null) {
            try { return c.getDeclaredField(name); } catch (NoSuchFieldException ignored) {}
            c = c.getSuperclass();
        }
        throw new NoSuchFieldException(name);
    }
}
