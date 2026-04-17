package com.ycw.poc.domain.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.ycw.poc.domain.exception.BusinessException;
import com.ycw.poc.domain.repository.ReservationRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class ReservationPolicyTest {

    @Mock
    private ReservationRepository reservationRepository;

    private ReservationPolicy policy;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        policy = new ReservationPolicy(reservationRepository);
    }

    @Test
    void shouldRejectInvalidDateOrder() {
        LocalDate start = LocalDate.of(2026, 4, 10);
        LocalDate end = LocalDate.of(2026, 4, 8);

        assertThrows(BusinessException.class, () -> policy.assertValidPeriod(start, end));
    }

    @Test
    void shouldRejectOverlappingReservation() {
        when(reservationRepository.hasOverlap(anyString(), any(), any())).thenReturn(true);

        assertThrows(
            BusinessException.class,
            () -> policy.assertNoOverlap("v1", LocalDate.of(2026, 4, 5), LocalDate.of(2026, 4, 7))
        );
    }

    @Test
    void shouldAcceptNonOverlappingReservation() {
        when(reservationRepository.hasOverlap(anyString(), any(), any())).thenReturn(false);

        assertDoesNotThrow(
            () -> policy.assertNoOverlap("v1", LocalDate.of(2026, 4, 5), LocalDate.of(2026, 4, 7))
        );
    }
}
