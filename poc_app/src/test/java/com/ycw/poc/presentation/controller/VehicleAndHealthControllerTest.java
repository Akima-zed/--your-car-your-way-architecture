package com.ycw.poc.presentation.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class VehicleAndHealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldExposeHealthEndpoint() throws Exception {
        mockMvc.perform(get("/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void shouldListVehiclesWithoutFilters() throws Exception {
        mockMvc.perform(get("/vehicles"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").exists())
            .andExpect(jsonPath("$[0].city").exists())
            .andExpect(jsonPath("$[0].category").exists())
            .andExpect(jsonPath("$[0].pricePerDay").exists());
    }

    @Test
    void shouldFilterVehiclesByCityCategoryAndPrice() throws Exception {
        mockMvc.perform(get("/vehicles")
                .param("city", "Paris")
                .param("category", "SUV")
                .param("maxPrice", "130"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].city").value("Paris"))
            .andExpect(jsonPath("$[0].category").value("SUV"));
    }
}
