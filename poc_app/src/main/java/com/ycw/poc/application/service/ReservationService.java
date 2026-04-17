package com.ycw.poc.application.service;

import com.ycw.poc.domain.exception.BusinessException;
import com.ycw.poc.domain.model.Reservation;
import com.ycw.poc.domain.model.ReservationStatus;
import com.ycw.poc.domain.repository.ReservationRepository;
import com.ycw.poc.domain.service.ReservationPolicy;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ReservationPolicy reservationPolicy;

    public ReservationService(ReservationRepository reservationRepository, ReservationPolicy reservationPolicy) {
        this.reservationRepository = reservationRepository;
        this.reservationPolicy = reservationPolicy;
    }

    public Reservation create(String userId, String vehicleId, LocalDate startDate, LocalDate endDate) {
        if (userId == null || userId.isBlank()) {
            throw new BusinessException("userId is required");
        }
        if (vehicleId == null || vehicleId.isBlank()) {
            throw new BusinessException("vehicleId is required");
        }
        reservationPolicy.assertValidPeriod(startDate, endDate);
        reservationPolicy.assertNoOverlap(vehicleId, startDate, endDate);

        Reservation reservation = new Reservation(
            UUID.randomUUID().toString(),
            userId,
            vehicleId,
            startDate,
            endDate,
            ReservationStatus.CONFIRMED
        );
        return reservationRepository.save(reservation);
    }

    public Optional<Reservation> getById(String reservationId) {
        return reservationRepository.findById(reservationId);
    }
}
