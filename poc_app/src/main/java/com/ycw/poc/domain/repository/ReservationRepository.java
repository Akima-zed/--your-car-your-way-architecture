package com.ycw.poc.domain.repository;

import com.ycw.poc.domain.model.Reservation;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository {
    Reservation save(Reservation reservation);
    Optional<Reservation> findById(String id);
    List<Reservation> findByVehicleId(String vehicleId);
    boolean hasOverlap(String vehicleId, LocalDate startDate, LocalDate endDate);
}
