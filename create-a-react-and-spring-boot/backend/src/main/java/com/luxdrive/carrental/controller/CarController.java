package com.luxdrive.carrental.controller;

import com.luxdrive.carrental.dto.AvailabilityResponse;
import com.luxdrive.carrental.dto.CarResponse;
import com.luxdrive.carrental.service.CarService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {
    private final CarService carService;

    @GetMapping
    public List<CarResponse> cars(
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate pickupDate,
            @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE) LocalDate returnDate,
            @RequestParam(required = false) String category) {
        return carService.listCars(pickupDate, returnDate, category);
    }

    @GetMapping("/{id}/availability")
    public AvailabilityResponse availability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate pickupDate,
            @RequestParam @DateTimeFormat(iso = ISO.DATE) LocalDate returnDate) {
        return carService.availability(id, pickupDate, returnDate);
    }
}
