package nl.cartax.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record CalculateRequest(

        @NotNull
        @DecimalMin(value = "0",      message = "weight_kg must be >= 0")
        @DecimalMax(value = "10000",  message = "weight_kg must be <= 10000")
        Double weightKg,

        @NotBlank
        @Pattern(regexp = "^(petrol|diesel|electric)$",
                 message = "fuel_type must be petrol, diesel or electric")
        String fuelType,

        @NotNull
        @DecimalMin(value = "0",   message = "co2_emissions must be >= 0")
        @DecimalMax(value = "1000", message = "co2_emissions must be <= 1000")
        Double co2Emissions,

        @NotBlank
        String province,

        LocalDate referenceDate
) {}
