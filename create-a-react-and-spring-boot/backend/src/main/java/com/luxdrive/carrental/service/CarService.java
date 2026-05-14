package com.luxdrive.carrental.service;

import com.luxdrive.carrental.domain.BookingStatus;
import com.luxdrive.carrental.domain.Car;
import com.luxdrive.carrental.dto.AvailabilityResponse;
import com.luxdrive.carrental.dto.CarRequest;
import com.luxdrive.carrental.dto.CarResponse;
import com.luxdrive.carrental.repository.BookingRepository;
import com.luxdrive.carrental.repository.CarRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CarService {
    private static final List<BookingStatus> BLOCKING_STATUSES = List.of(BookingStatus.CONFIRMED, BookingStatus.ACTIVE);

    private final CarRepository carRepository;
    private final BookingRepository bookingRepository;

    @Transactional(readOnly = true)
    public List<CarResponse> listCars(LocalDate pickupDate, LocalDate returnDate, String category) {
        List<Car> cars = category == null || category.isBlank()
                ? carRepository.findByActiveTrueOrderByPricePerDayAsc()
                : carRepository.findByActiveTrueAndCategoryIgnoreCaseOrderByPricePerDayAsc(category.trim());

        return cars.stream()
                .map(car -> CarResponse.from(car, areDatesPresent(pickupDate, returnDate)
                        ? isAvailable(car, pickupDate, returnDate)
                        : true))
                .toList();
    }

    @Transactional(readOnly = true)
    public AvailabilityResponse availability(Long carId, LocalDate pickupDate, LocalDate returnDate) {
        Car car = findActiveCar(carId);
        validateDates(pickupDate, returnDate);
        long days = ChronoUnit.DAYS.between(pickupDate, returnDate);
        BigDecimal estimatedPrice = car.getPricePerDay().multiply(BigDecimal.valueOf(days));
        return new AvailabilityResponse(car.getId(), isAvailable(car, pickupDate, returnDate), days, estimatedPrice);
    }

    @Transactional
    public CarResponse create(CarRequest request) {
        Car car = new Car();
        applyRequest(car, request);
        return CarResponse.from(carRepository.save(car), true);
    }

    @Transactional
    public CarResponse update(Long id, CarRequest request) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Car not found"));
        applyRequest(car, request);
        return CarResponse.from(carRepository.save(car), true);
    }

    public boolean isAvailable(Car car, LocalDate pickupDate, LocalDate returnDate) {
        validateDates(pickupDate, returnDate);
        return Boolean.TRUE.equals(car.getActive()) && !bookingRepository
                .existsByCar_IdAndStatusInAndPickupDateLessThanAndReturnDateGreaterThan(
                        car.getId(),
                        BLOCKING_STATUSES,
                        returnDate,
                        pickupDate);
    }

    public Car findActiveCar(Long carId) {
        return carRepository.findById(carId)
                .filter(car -> Boolean.TRUE.equals(car.getActive()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Car not found"));
    }

    public void validateDates(LocalDate pickupDate, LocalDate returnDate) {
        if (!areDatesPresent(pickupDate, returnDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pickup and return dates are required");
        }
        if (!returnDate.isAfter(pickupDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Return date must be after pickup date");
        }
    }

    private boolean areDatesPresent(LocalDate pickupDate, LocalDate returnDate) {
        return pickupDate != null && returnDate != null;
    }

    private void applyRequest(Car car, CarRequest request) {
        car.setBrand(request.brand().trim());
        car.setModel(request.model().trim());
        car.setCategory(request.category().trim());
        car.setYear(request.year());
        car.setSeats(request.seats());
        car.setTransmission(request.transmission().trim());
        car.setFuelType(request.fuelType().trim());
        car.setMileage(request.mileage());
        car.setPricePerDay(request.pricePerDay());
        car.setRating(request.rating());
        car.setLocation(request.location().trim());
        car.setImageUrl(request.imageUrl().trim());
        car.setDescription(request.description().trim());
        car.setFeatures(request.features() == null ? new ArrayList<>() : new ArrayList<>(request.features()));
        car.setActive(request.active() == null || request.active());
    }
}
