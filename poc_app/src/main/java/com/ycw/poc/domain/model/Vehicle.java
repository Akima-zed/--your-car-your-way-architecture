package com.ycw.poc.domain.model;

import java.math.BigDecimal;

public record Vehicle(
    String id,
    String city,
    String category,
    BigDecimal pricePerDay,
    boolean available
) {
}
