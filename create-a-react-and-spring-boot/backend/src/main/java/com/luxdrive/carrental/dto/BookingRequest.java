package com.luxdrive.carrental.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record BookingRequest(
        @NotNull Long carId,
        @NotNull @FutureOrPresent LocalDate pickupDate,
        @NotNull LocalDate returnDate,
        @NotBlank String pickupLocation) {
}
