package nl.cartax.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CalculateResponse(
        BigDecimal mrbYearly,
        BigDecimal mrbQuarterlyBase,
        BigDecimal mrbYearlyBase,
        BigDecimal opcentenPercentage,
        BigDecimal bpmOneTime,
        BigDecimal totalFirstYear,
        LocalDate  referenceDate,
        String     currency
) {}
