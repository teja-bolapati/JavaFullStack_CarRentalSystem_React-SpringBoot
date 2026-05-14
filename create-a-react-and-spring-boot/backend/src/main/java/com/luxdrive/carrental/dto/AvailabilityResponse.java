package com.luxdrive.carrental.dto;

import java.math.BigDecimal;

public record AvailabilityResponse(
        Long carId,
        Boolean available,
        Long durationDays,
        BigDecimal estimatedPrice) {
}
