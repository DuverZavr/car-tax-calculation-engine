package nl.cartax.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyTest {

    @Test
    void normalizeSetsInternalScale() {
        assertThat(Money.normalize(new BigDecimal("12.3"))).hasScaleOf(Money.INTERNAL_SCALE);
        assertThat(Money.normalize(new BigDecimal("12.3"))).isEqualByComparingTo("12.3000");
    }

    @Test
    void displayRoundsToTwoDecimals() {
        assertThat(Money.display(new BigDecimal("12.345"))).isEqualByComparingTo("12.35");
        assertThat(Money.display(new BigDecimal("12.344"))).isEqualByComparingTo("12.34");
    }

    @Test
    void nullInputBecomesZero() {
        assertThat(Money.normalize(null)).isEqualByComparingTo("0");
        assertThat(Money.display(null)).isEqualByComparingTo("0.00");
    }
}
