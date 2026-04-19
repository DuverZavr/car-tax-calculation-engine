package nl.cartax.service;

import nl.cartax.api.dto.CalculateRequest;
import nl.cartax.api.dto.CalculateResponse;
import nl.cartax.domain.FuelType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

@Service
public class CalculationService {

    private final MrbCalculator mrbCalculator;
    private final BpmCalculator bpmCalculator;
    private final Clock clock;

    public CalculationService(MrbCalculator mrbCalculator, BpmCalculator bpmCalculator, Clock clock) {
        this.mrbCalculator = mrbCalculator;
        this.bpmCalculator = bpmCalculator;
        this.clock = clock;
    }

    public CalculateResponse calculate(CalculateRequest request) {
        LocalDate onDate = request.referenceDate() != null ? request.referenceDate() : LocalDate.now(clock);

        FuelType fuelType = FuelType.fromDb(request.fuelType());
        BigDecimal weight = BigDecimal.valueOf(request.weightKg());
        BigDecimal co2    = BigDecimal.valueOf(request.co2Emissions());

        MrbCalculator.Result mrb = mrbCalculator.calculate(weight, fuelType, request.province(), onDate);
        BpmCalculator.Result bpm = bpmCalculator.calculate(co2, fuelType, onDate);

        BigDecimal totalFirstYear = Money.normalize(mrb.annualTotal().add(bpm.oneTimeAmount()));

        return new CalculateResponse(
                Money.display(mrb.annualTotal()),
                Money.display(mrb.quarterlyBase()),
                Money.display(mrb.annualBase()),
                Money.display(mrb.opcentenPercentage()),
                Money.display(bpm.oneTimeAmount()),
                Money.display(totalFirstYear),
                onDate,
                "EUR"
        );
    }
}
