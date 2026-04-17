package com.ycw.poc.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ReservationRequest(
    @NotBlank String userId,
    @NotBlank String vehicleId,
    @NotNull LocalDate startDate,
    @NotNull LocalDate endDate
) {
}
