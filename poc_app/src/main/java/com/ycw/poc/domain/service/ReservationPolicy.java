package com.ycw.poc.domain.service;

import com.ycw.poc.domain.exception.BusinessException;
import com.ycw.poc.domain.repository.ReservationRepository;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

@Component
public class ReservationPolicy {

    private final ReservationRepository reservationRepository;

    public ReservationPolicy(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public void assertValidPeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new BusinessException("startDate must be before or equal to endDate");
        }
    }

    public void assertNoOverlap(String vehicleId, LocalDate startDate, LocalDate endDate) {
        if (reservationRepository.hasOverlap(vehicleId, startDate, endDate)) {
            throw new BusinessException("vehicle already reserved for requested dates");
        }
    }
}
