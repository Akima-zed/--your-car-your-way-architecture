package com.ycw.poc.presentation.controller;

import com.ycw.poc.application.service.ReservationService;
import com.ycw.poc.domain.model.Reservation;
import com.ycw.poc.presentation.dto.ReservationRequest;
import com.ycw.poc.presentation.dto.ReservationResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private static final Logger log = LoggerFactory.getLogger(ReservationController.class);

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@Valid @RequestBody ReservationRequest request) {
        log.info("reservation_create userId={} vehicleId={} startDate={} endDate={}",
            request.userId(), request.vehicleId(), request.startDate(), request.endDate());

        Reservation reservation = reservationService.create(
            request.userId(),
            request.vehicleId(),
            request.startDate(),
            request.endDate()
        );
        return ReservationResponse.from(reservation);
    }

    @GetMapping("/{reservationId}")
    public ReservationResponse getById(@PathVariable String reservationId) {
        return reservationService
            .getById(reservationId)
            .map(ReservationResponse::from)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "reservation not found"));
    }
}
