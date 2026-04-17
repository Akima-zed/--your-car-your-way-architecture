package com.ycw.poc.presentation.dto;

import com.ycw.poc.domain.model.Reservation;
import java.time.LocalDate;

public record ReservationResponse(
    String id,
    String userId,
    String vehicleId,
    LocalDate startDate,
    LocalDate endDate,
    String status
) {
    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
            reservation.id(),
            reservation.userId(),
            reservation.vehicleId(),
            reservation.startDate(),
            reservation.endDate(),
            reservation.status().name()
        );
    }
}
