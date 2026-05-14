package com.luxdrive.carrental.repository;

import com.luxdrive.carrental.domain.Car;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRepository extends JpaRepository<Car, Long> {
    List<Car> findByActiveTrueOrderByPricePerDayAsc();

    List<Car> findByActiveTrueAndCategoryIgnoreCaseOrderByPricePerDayAsc(String category);
}
