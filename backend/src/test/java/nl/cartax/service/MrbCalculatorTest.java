package nl.cartax.service;

import nl.cartax.domain.FuelType;
import nl.cartax.domain.ParameterType;
import nl.cartax.domain.ProvinceSurcharge;
import nl.cartax.domain.TaxBracket;
import nl.cartax.domain.TaxRule;
import nl.cartax.repository.ProvinceSurchargeRepository;
import nl.cartax.repository.TaxRuleRepository;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MrbCalculatorTest {

    private static final LocalDate ON_DATE = LocalDate.of(2024, 6, 1);

    @Test
    void computesAnnualMrbWithOpcenten() {
        TaxRuleRepository rules = mock(TaxRuleRepository.class);
        ProvinceSurchargeRepository surcharges = mock(ProvinceSurchargeRepository.class);

        TaxRule rule = buildRule(
                bracket(ParameterType.WEIGHT, FuelType.PETROL, "1000", "1500", "0.08", "65.50")
        );
        when(rules.findActiveRulesWithBrackets(eq("MRB"), any())).thenReturn(List.of(rule));

        ProvinceSurcharge province = new ProvinceSurcharge();
        setField(province, "province",   "Noord-Holland");
        setField(province, "percentage", new BigDecimal("67.9000"));
        when(surcharges.findActive(eq("Noord-Holland"), any())).thenReturn(Optional.of(province));

        MrbCalculator calc = new MrbCalculator(rules, surcharges);

        MrbCalculator.Result result = calc.calculate(
                new BigDecimal("1200"), FuelType.PETROL, "Noord-Holland", ON_DATE);

        // quarterly = 65.50 + 0.08*(1200-1000) = 81.50
        assertThat(result.quarterlyBase()).isEqualByComparingTo("81.5000");
        // annual base = 4 * 81.50 = 326.00
        assertThat(result.annualBase()).isEqualByComparingTo("326.0000");
        // annual total = 326.00 * (1 + 0.679) = 326.00 * 1.679 = 547.354
        assertThat(result.annualTotal()).isEqualByComparingTo("547.3540");
    }

    @Test
    void rejectsUnknownProvince() {
        TaxRuleRepository rules = mock(TaxRuleRepository.class);
        ProvinceSurchargeRepository surcharges = mock(ProvinceSurchargeRepository.class);

        when(rules.findActiveRulesWithBrackets(any(), any())).thenReturn(List.of(buildRule(
                bracket(ParameterType.WEIGHT, FuelType.PETROL, "0", null, "0", "10")
        )));
        when(surcharges.findActive(any(), any())).thenReturn(Optional.empty());

        MrbCalculator calc = new MrbCalculator(rules, surcharges);

        assertThatThrownBy(() -> calc.calculate(
                new BigDecimal("1000"), FuelType.PETROL, "Atlantis", ON_DATE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Atlantis");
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
