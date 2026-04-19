package nl.cartax.api;

import jakarta.validation.Valid;
import nl.cartax.api.dto.CalculateRequest;
import nl.cartax.api.dto.CalculateResponse;
import nl.cartax.api.dto.MetadataResponse;
import nl.cartax.domain.FuelType;
import nl.cartax.repository.ProvinceSurchargeRepository;
import nl.cartax.service.CalculationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CalculatorController {

    private final CalculationService calculationService;
    private final ProvinceSurchargeRepository provinceSurchargeRepository;
    private final Clock clock;

    public CalculatorController(CalculationService calculationService,
                                ProvinceSurchargeRepository provinceSurchargeRepository,
                                Clock clock) {
        this.calculationService = calculationService;
        this.provinceSurchargeRepository = provinceSurchargeRepository;
        this.clock = clock;
    }

    @PostMapping("/calculate")
    public CalculateResponse calculate(@Valid @RequestBody CalculateRequest request) {
        return calculationService.calculate(request);
    }

    @GetMapping("/metadata")
    public MetadataResponse metadata() {
        List<String> provinces = provinceSurchargeRepository.findActiveProvinceNames(LocalDate.now(clock));
        List<String> fuels = Arrays.stream(FuelType.values()).map(FuelType::dbValue).toList();
        return new MetadataResponse(provinces, fuels);
    }

    @GetMapping("/health")
    public String health() {
        return "ok";
    }
}
