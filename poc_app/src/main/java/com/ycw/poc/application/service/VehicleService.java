package com.ycw.poc.application.service;

import com.ycw.poc.domain.model.Vehicle;
import com.ycw.poc.domain.repository.VehicleRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public List<Vehicle> search(String city, String category, BigDecimal maxPrice) {
        return vehicleRepository.search(city, category, maxPrice);
    }
}
