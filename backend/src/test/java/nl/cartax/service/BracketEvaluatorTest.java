package nl.cartax.service;

import nl.cartax.domain.FuelType;
import nl.cartax.domain.ParameterType;
import nl.cartax.domain.TaxBracket;
import nl.cartax.domain.TaxRule;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BracketEvaluatorTest {

    @Test
    void evaluatesPiecewiseLinearAcrossBrackets() {
        TaxRule rule = buildRule(
                bracket(ParameterType.WEIGHT, FuelType.PETROL, "0",    "500",  "0.04",  "18.00"),
                bracket(ParameterType.WEIGHT, FuelType.PETROL, "500",  "1000", "0.055", "38.00"),
                bracket(ParameterType.WEIGHT, FuelType.PETROL, "1000", null,   "0.08",  "65.50")
        );

        BigDecimal quarterly =
                BracketEvaluator.sumAcrossRules(List.of(rule), ParameterType.WEIGHT, FuelType.PETROL,
                        new BigDecimal("1200"));

        // 65.50 + 0.08 * (1200 - 1000) = 65.50 + 16 = 81.50
        assertThat(quarterly).isEqualByComparingTo(new BigDecimal("81.50"));
    }

    @Test
    void filtersByFuelType() {
        TaxRule rule = buildRule(
                bracket(ParameterType.WEIGHT, FuelType.PETROL,   "0", null, "0.04", "18.00"),
                bracket(ParameterType.WEIGHT, FuelType.DIESEL,   "0", null, "0.12", "56.70"),
                bracket(ParameterType.WEIGHT, FuelType.ELECTRIC, "0", null, "0.00",  "0.00")
        );

        BigDecimal diesel =
                BracketEvaluator.sumAcrossRules(List.of(rule), ParameterType.WEIGHT, FuelType.DIESEL,
                        new BigDecimal("1000"));

        // 56.70 + 0.12 * 1000 = 176.70
        assertThat(diesel).isEqualByComparingTo(new BigDecimal("176.70"));
    }

    @Test
    void returnsZeroWhenNoBracketMatches() {
        TaxRule rule = buildRule(
                bracket(ParameterType.CO2, FuelType.PETROL, "0", "50", "2", "0")
        );

        BigDecimal out =
                BracketEvaluator.sumAcrossRules(List.of(rule), ParameterType.CO2, FuelType.PETROL,
                        new BigDecimal("200"));

        assertThat(out).isEqualByComparingTo("0.0000");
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
