package com.ycw.poc.infrastructure.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class InMemoryVehicleRepositoryTest {

    private final InMemoryVehicleRepository repository = new InMemoryVehicleRepository();

    @Test
    void shouldReturnOnlyAvailableVehiclesWhenNoFilter() {
        var result = repository.search(null, null, null);

        assertThat(result).hasSize(3);
        assertThat(result).allMatch(v -> v.available());
    }

    @Test
    void shouldFilterByCity() {
        var result = repository.search("Paris", null, null);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(v -> v.city().equalsIgnoreCase("Paris"));
    }

    @Test
    void shouldFilterByCategory() {
        var result = repository.search(null, "CITY", null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).category()).isEqualTo("CITY");
    }

    @Test
    void shouldFilterByMaxPrice() {
        var result = repository.search(null, null, new BigDecimal("90"));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo("v2");
    }

    @Test
    void shouldCombineAllFilters() {
        var result = repository.search("Paris", "SUV", new BigDecimal("120"));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo("v1");
    }
}
