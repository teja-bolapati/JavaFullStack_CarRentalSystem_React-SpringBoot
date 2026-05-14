package com.luxdrive.carrental.config;

import com.luxdrive.carrental.domain.Booking;
import com.luxdrive.carrental.domain.BookingStatus;
import com.luxdrive.carrental.domain.Car;
import com.luxdrive.carrental.domain.User;
import com.luxdrive.carrental.domain.UserRole;
import com.luxdrive.carrental.repository.BookingRepository;
import com.luxdrive.carrental.repository.CarRepository;
import com.luxdrive.carrental.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final BookingRepository bookingRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedDatabase() {
        return args -> {
            User admin = userRepository.findByEmailIgnoreCase("admin@luxdrive.com")
                    .orElseGet(() -> userRepository.save(User.builder()
                            .fullName("Aarav Kapoor")
                            .email("admin@luxdrive.com")
                            .phone("+91 90000 10001")
                            .passwordHash(passwordEncoder.encode("Admin@123"))
                            .role(UserRole.ADMIN)
                            .build()));

            User customer = userRepository.findByEmailIgnoreCase("user@luxdrive.com")
                    .orElseGet(() -> userRepository.save(User.builder()
                            .fullName("Maya Sharma")
                            .email("user@luxdrive.com")
                            .phone("+91 90000 10002")
                            .passwordHash(passwordEncoder.encode("User@123"))
                            .role(UserRole.CUSTOMER)
                            .build()));

            if (carRepository.count() == 0) {
                carRepository.saveAll(seedCars());
            }

            if (bookingRepository.count() == 0) {
                List<Car> cars = carRepository.findByActiveTrueOrderByPricePerDayAsc();
                createSeedBooking(customer, cars.get(0), LocalDate.now().plusDays(4), LocalDate.now().plusDays(7), BookingStatus.CONFIRMED);
                createSeedBooking(admin, cars.get(2), LocalDate.now().minusDays(10), LocalDate.now().minusDays(6), BookingStatus.COMPLETED);
            }
        };
    }

    private void createSeedBooking(User user, Car car, LocalDate pickup, LocalDate dropoff, BookingStatus status) {
        long days = ChronoUnit.DAYS.between(pickup, dropoff);
        bookingRepository.save(Booking.builder()
                .user(user)
                .car(car)
                .pickupDate(pickup)
                .returnDate(dropoff)
                .durationDays(Math.toIntExact(days))
                .totalPrice(car.getPricePerDay().multiply(BigDecimal.valueOf(days)))
                .pickupLocation(car.getLocation())
                .status(status)
                .build());
    }

    private List<Car> seedCars() {
        return List.of(
                car("Mercedes-Benz", "S-Class", "Executive", 2025, 5, "9-Speed Automatic", "Petrol Hybrid", 5400,
                        "21500.00", "4.95", "Bengaluru Signature Lounge",
                        "https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=1400&q=85",
                        "A quiet flagship sedan with chauffeur-grade rear comfort and a glass-smooth cabin.",
                        List.of("Panoramic roof", "Executive rear seats", "Burmester audio")),
                car("Porsche", "911 Carrera", "Sports", 2024, 4, "8-Speed PDK", "Petrol", 3100,
                        "32500.00", "4.98", "Mumbai Coastal Garage",
                        "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=1400&q=85",
                        "A precise sports coupe tuned for weekend escapes and high-touch arrivals.",
                        List.of("Sport Chrono", "Adaptive suspension", "Ceramic brakes")),
                car("Range Rover", "Autobiography", "SUV", 2025, 5, "8-Speed Automatic", "Diesel Hybrid", 6200,
                        "28500.00", "4.92", "Delhi Aerocity Atelier",
                        "https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=1400&q=85",
                        "A commanding luxury SUV with deep leather seating and refined long-distance composure.",
                        List.of("Air suspension", "Massage seats", "Terrain response")),
                car("BMW", "i7 xDrive60", "Electric", 2025, 5, "Single-Speed", "Electric", 1800,
                        "25500.00", "4.91", "Hyderabad Financial District",
                        "https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=1400&q=85",
                        "An electric limousine for silent city transfers and premium executive travel.",
                        List.of("Rear theatre screen", "EV fast charge", "Sky lounge roof")),
                car("Lamborghini", "Huracan Evo", "Supercar", 2023, 2, "7-Speed Dual-Clutch", "Petrol", 7300,
                        "58000.00", "4.99", "Goa Marina Collection",
                        "https://images.unsplash.com/photo-1544636331-e26879cd4d9b?auto=format&fit=crop&w=1400&q=85",
                        "A dramatic supercar for statement drives, curated events, and unforgettable handovers.",
                        List.of("V10 performance", "Launch control", "Carbon details")),
                car("Tesla", "Model S Plaid", "Electric", 2024, 5, "Single-Speed", "Electric", 2400,
                        "23500.00", "4.89", "Pune Koregaon Park",
                        "https://images.unsplash.com/photo-1560958089-b8a1929cea89?auto=format&fit=crop&w=1400&q=85",
                        "A high-output EV with restrained luxury, instant torque, and a tech-forward cockpit.",
                        List.of("Tri-motor AWD", "Autopilot ready", "Premium connectivity")));
    }

    private Car car(
            String brand,
            String model,
            String category,
            Integer year,
            Integer seats,
            String transmission,
            String fuelType,
            Integer mileage,
            String price,
            String rating,
            String location,
            String imageUrl,
            String description,
            List<String> features) {
        return Car.builder()
                .brand(brand)
                .model(model)
                .category(category)
                .year(year)
                .seats(seats)
                .transmission(transmission)
                .fuelType(fuelType)
                .mileage(mileage)
                .pricePerDay(new BigDecimal(price))
                .rating(new BigDecimal(rating))
                .location(location)
                .imageUrl(imageUrl)
                .description(description)
                .features(new ArrayList<>(features))
                .active(true)
                .build();
    }
}
