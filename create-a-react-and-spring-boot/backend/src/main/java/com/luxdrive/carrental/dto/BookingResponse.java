package com.luxdrive.carrental.dto;

import com.luxdrive.carrental.domain.Booking;
import com.luxdrive.carrental.domain.BookingStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record BookingResponse(
        Long id,
        Long carId,
        String carName,
        String carImageUrl,
        Long userId,
        String customerName,
        String customerEmail,
        LocalDate pickupDate,
        LocalDate returnDate,
        Integer durationDays,
        BigDecimal totalPrice,
        String pickupLocation,
        BookingStatus status,
        Instant bookedAt) {
    public static BookingResponse from(Booking booking) {
        var car = booking.getCar();
        var user = booking.getUser();
        return new BookingResponse(
                booking.getId(),
                car.getId(),
                car.getBrand() + " " + car.getModel(),
                car.getImageUrl(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                booking.getPickupDate(),
                booking.getReturnDate(),
                booking.getDurationDays(),
                booking.getTotalPrice(),
                booking.getPickupLocation(),
                booking.getStatus(),
                booking.getBookedAt());
    }
}
