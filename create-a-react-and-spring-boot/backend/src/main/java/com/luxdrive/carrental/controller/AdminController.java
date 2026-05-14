package com.luxdrive.carrental.controller;

import com.luxdrive.carrental.dto.BookingResponse;
import com.luxdrive.carrental.dto.BookingStatusRequest;
import com.luxdrive.carrental.dto.CarRequest;
import com.luxdrive.carrental.dto.CarResponse;
import com.luxdrive.carrental.dto.DashboardStatsResponse;
import com.luxdrive.carrental.service.AuthService;
import com.luxdrive.carrental.service.BookingService;
import com.luxdrive.carrental.service.CarService;
import com.luxdrive.carrental.service.DashboardService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AuthService authService;
    private final BookingService bookingService;
    private final CarService carService;
    private final DashboardService dashboardService;

    @GetMapping("/stats")
    public DashboardStatsResponse stats(@RequestHeader(value = "Authorization", required = false) String authorization) {
        authService.requireAdmin(authorization);
        return dashboardService.stats();
    }

    @GetMapping("/bookings")
    public List<BookingResponse> bookings(@RequestHeader(value = "Authorization", required = false) String authorization) {
        authService.requireAdmin(authorization);
        return bookingService.allBookings();
    }

    @PatchMapping("/bookings/{id}/status")
    public BookingResponse updateStatus(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @Valid @RequestBody BookingStatusRequest request) {
        authService.requireAdmin(authorization);
        return bookingService.updateStatus(id, request.status());
    }

    @PostMapping("/cars")
    public CarResponse createCar(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody CarRequest request) {
        authService.requireAdmin(authorization);
        return carService.create(request);
    }

    @PutMapping("/cars/{id}")
    public CarResponse updateCar(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @Valid @RequestBody CarRequest request) {
        authService.requireAdmin(authorization);
        return carService.update(id, request);
    }
}
