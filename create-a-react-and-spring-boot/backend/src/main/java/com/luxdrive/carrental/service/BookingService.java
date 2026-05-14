package com.luxdrive.carrental.service;

import com.luxdrive.carrental.domain.Booking;
import com.luxdrive.carrental.domain.BookingStatus;
import com.luxdrive.carrental.domain.Car;
import com.luxdrive.carrental.domain.User;
import com.luxdrive.carrental.dto.BookingRequest;
import com.luxdrive.carrental.dto.BookingResponse;
import com.luxdrive.carrental.repository.BookingRepository;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final CarService carService;

    @Transactional
    public BookingResponse book(User user, BookingRequest request) {
        Car car = carService.findActiveCar(request.carId());
        carService.validateDates(request.pickupDate(), request.returnDate());

        if (!carService.isAvailable(car, request.pickupDate(), request.returnDate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This car is already booked for those dates");
        }

        long days = ChronoUnit.DAYS.between(request.pickupDate(), request.returnDate());
        BigDecimal total = car.getPricePerDay().multiply(BigDecimal.valueOf(days));
        Booking booking = Booking.builder()
                .user(user)
                .car(car)
                .pickupDate(request.pickupDate())
                .returnDate(request.returnDate())
                .durationDays(Math.toIntExact(days))
                .totalPrice(total)
                .pickupLocation(request.pickupLocation().trim())
                .status(BookingStatus.CONFIRMED)
                .build();

        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> history(User user) {
        return bookingRepository.findByUser_IdOrderByBookedAtDesc(user.getId())
                .stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> allBookings() {
        return bookingRepository.findAllByOrderByBookedAtDesc()
                .stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional
    public BookingResponse updateStatus(Long bookingId, BookingStatus status) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
        booking.setStatus(status);
        return BookingResponse.from(bookingRepository.save(booking));
    }
}
