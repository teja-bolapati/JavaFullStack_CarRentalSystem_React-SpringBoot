package com.luxdrive.carrental.repository;

import com.luxdrive.carrental.domain.Booking;
import com.luxdrive.carrental.domain.BookingStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsByCar_IdAndStatusInAndPickupDateLessThanAndReturnDateGreaterThan(
            Long carId,
            Collection<BookingStatus> statuses,
            LocalDate returnDate,
            LocalDate pickupDate);

    List<Booking> findByUser_IdOrderByBookedAtDesc(Long userId);

    List<Booking> findAllByOrderByBookedAtDesc();
}
