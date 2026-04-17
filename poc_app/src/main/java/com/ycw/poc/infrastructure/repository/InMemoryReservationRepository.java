package com.ycw.poc.infrastructure.repository;

import com.ycw.poc.domain.model.Reservation;
import com.ycw.poc.domain.repository.ReservationRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryReservationRepository implements ReservationRepository {

    private final List<Reservation> reservations = new CopyOnWriteArrayList<>();

    @Override
    public Reservation save(Reservation reservation) {
        reservations.add(reservation);
        return reservation;
    }

    @Override
    public Optional<Reservation> findById(String id) {
        return reservations.stream().filter(r -> r.id().equals(id)).findFirst();
    }

    @Override
    public List<Reservation> findByVehicleId(String vehicleId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation reservation : reservations) {
            if (reservation.vehicleId().equals(vehicleId)) {
                result.add(reservation);
            }
        }
        return result;
    }

    @Override
    public boolean hasOverlap(String vehicleId, LocalDate startDate, LocalDate endDate) {
        return findByVehicleId(vehicleId).stream().anyMatch(existing ->
            !endDate.isBefore(existing.startDate()) && !startDate.isAfter(existing.endDate())
        );
    }
}
