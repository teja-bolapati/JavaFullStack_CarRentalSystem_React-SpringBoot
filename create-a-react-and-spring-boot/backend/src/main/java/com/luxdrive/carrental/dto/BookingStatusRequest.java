package com.luxdrive.carrental.dto;

import com.luxdrive.carrental.domain.BookingStatus;
import jakarta.validation.constraints.NotNull;

public record BookingStatusRequest(@NotNull BookingStatus status) {
}
