package com.luxdrive.carrental.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public record CarRequest(
        @NotBlank String brand,
        @NotBlank String model,
        @NotBlank String category,
        @NotNull @Min(2018) @Max(2035) Integer year,
        @NotNull @Min(2) @Max(8) Integer seats,
        @NotBlank String transmission,
        @NotBlank String fuelType,
        @NotNull @Min(0) Integer mileage,
        @NotNull @DecimalMin("1.0") BigDecimal pricePerDay,
        @NotNull @DecimalMin("1.0") BigDecimal rating,
        @NotBlank String location,
        @NotBlank String imageUrl,
        @NotBlank String description,
        List<String> features,
        Boolean active) {
}
