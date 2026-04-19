package nl.cartax.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Money helpers. All internal calculations use {@link BigDecimal} with a 4-decimal working scale,
 * which is standard for finance (matches NUMERIC(19,4) in the database and ISO 20022 currency amounts).
 * Final user-facing amounts are rounded to 2 decimals.
 */
public final class Money {

    /** Working context for intermediate computations. */
    public static final MathContext WORKING = new MathContext(34, RoundingMode.HALF_UP);

    /** Internal storage scale (matches DB NUMERIC(19,4)). */
    public static final int INTERNAL_SCALE = 4;

    /** Presentation scale for user-facing amounts. */
    public static final int DISPLAY_SCALE = 2;

    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(INTERNAL_SCALE, RoundingMode.HALF_UP);

    private Money() {}

    public static BigDecimal normalize(BigDecimal amount) {
        if (amount == null) return ZERO;
        return amount.setScale(INTERNAL_SCALE, RoundingMode.HALF_UP);
    }

    public static BigDecimal display(BigDecimal amount) {
        if (amount == null) return BigDecimal.ZERO.setScale(DISPLAY_SCALE);
        return amount.setScale(DISPLAY_SCALE, RoundingMode.HALF_UP);
    }
}
