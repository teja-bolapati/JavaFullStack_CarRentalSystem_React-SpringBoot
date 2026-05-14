package com.luxdrive.carrental.service;

import com.luxdrive.carrental.domain.UserRole;
import com.luxdrive.carrental.dto.DashboardStatsResponse;
import com.luxdrive.carrental.repository.BookingRepository;
import com.luxdrive.carrental.repository.CarRepository;
import com.luxdrive.carrental.repository.UserRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final CarRepository carRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public DashboardStatsResponse stats() {
        BigDecimal revenue = bookingRepository.findAll()
                .stream()
                .map(booking -> booking.getTotalPrice())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long customers = userRepository.findAll()
                .stream()
                .filter(user -> user.getRole() == UserRole.CUSTOMER)
                .count();
        return new DashboardStatsResponse(carRepository.count(), bookingRepository.count(), customers, revenue);
    }
}
