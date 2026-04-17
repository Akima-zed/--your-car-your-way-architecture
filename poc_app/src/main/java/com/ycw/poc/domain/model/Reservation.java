package com.ycw.poc.domain.model;

import java.time.LocalDate;

public record Reservation(
    String id,
    String userId,
    String vehicleId,
    LocalDate startDate,
    LocalDate endDate,
    ReservationStatus status
) {
}
