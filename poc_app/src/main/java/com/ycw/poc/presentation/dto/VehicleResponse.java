package com.ycw.poc.presentation.dto;

import com.ycw.poc.domain.model.Vehicle;
import java.math.BigDecimal;

public record VehicleResponse(
    String id,
    String city,
    String category,
    BigDecimal pricePerDay
) {
    public static VehicleResponse from(Vehicle vehicle) {
        return new VehicleResponse(vehicle.id(), vehicle.city(), vehicle.category(), vehicle.pricePerDay());
    }
}
