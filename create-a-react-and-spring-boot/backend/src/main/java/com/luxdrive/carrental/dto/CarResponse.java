package com.luxdrive.carrental.dto;

import com.luxdrive.carrental.domain.Car;
import java.math.BigDecimal;
import java.util.List;

public record CarResponse(
        Long id,
        String brand,
        String model,
        String category,
        Integer year,
        Integer seats,
        String transmission,
        String fuelType,
        Integer mileage,
        BigDecimal pricePerDay,
        BigDecimal rating,
        String location,
        String imageUrl,
        String description,
        List<String> features,
        Boolean available) {
    public static CarResponse from(Car car, Boolean available) {
        return new CarResponse(
                car.getId(),
                car.getBrand(),
                car.getModel(),
                car.getCategory(),
                car.getYear(),
                car.getSeats(),
                car.getTransmission(),
                car.getFuelType(),
                car.getMileage(),
                car.getPricePerDay(),
                car.getRating(),
                car.getLocation(),
                car.getImageUrl(),
                car.getDescription(),
                car.getFeatures(),
                available);
    }
}
