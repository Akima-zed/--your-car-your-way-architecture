package com.ycw.poc.infrastructure.repository;

import com.ycw.poc.domain.model.Vehicle;
import com.ycw.poc.domain.repository.VehicleRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryVehicleRepository implements VehicleRepository {

    private static final List<Vehicle> VEHICLES = List.of(
        new Vehicle("v1", "Paris", "SUV", new BigDecimal("120"), true),
        new Vehicle("v2", "Lyon", "CITY", new BigDecimal("70"), true),
        new Vehicle("v3", "Paris", "SEDAN", new BigDecimal("95"), true),
        new Vehicle("v4", "Marseille", "SUV", new BigDecimal("85"), false)
    );

    @Override
    public List<Vehicle> search(String city, String category, BigDecimal maxPrice) {
        Stream<Vehicle> stream = VEHICLES.stream().filter(Vehicle::available);

        if (city != null && !city.isBlank()) {
            stream = stream.filter(v -> v.city().equalsIgnoreCase(city));
        }
        if (category != null && !category.isBlank()) {
            stream = stream.filter(v -> v.category().equalsIgnoreCase(category));
        }
        if (maxPrice != null) {
            stream = stream.filter(v -> v.pricePerDay().compareTo(maxPrice) <= 0);
        }
        return stream.toList();
    }
}
