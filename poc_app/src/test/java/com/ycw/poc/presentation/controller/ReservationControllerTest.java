package com.ycw.poc.presentation.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateAndFetchReservation() throws Exception {
        String payload = """
            {
              \"userId\": \"u1\",
              \"vehicleId\": \"v1\",
              \"startDate\": \"2026-04-05\",
              \"endDate\": \"2026-04-07\"
            }
            """;

        String reservationId = mockMvc.perform(post("/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("CONFIRMED"))
            .andReturn()
            .getResponse()
            .getContentAsString()
            .replaceAll(".*\\\"id\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(get("/reservations/{id}", reservationId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(reservationId));
    }

    @Test
    void shouldRejectOverlapReservation() throws Exception {
        String payload = """
            {
              \"userId\": \"u1\",
              \"vehicleId\": \"v2\",
              \"startDate\": \"2026-04-08\",
              \"endDate\": \"2026-04-10\"
            }
            """;

        mockMvc.perform(post("/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("vehicle already reserved for requested dates"));
    }
}
