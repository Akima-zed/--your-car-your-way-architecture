package com.ycw.poc.domain.repository;

import com.ycw.poc.domain.model.Vehicle;
import java.math.BigDecimal;
import java.util.List;

public interface VehicleRepository {
    List<Vehicle> search(String city, String category, BigDecimal maxPrice);
}
