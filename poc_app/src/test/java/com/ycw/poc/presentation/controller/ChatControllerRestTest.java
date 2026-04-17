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
class ChatControllerRestTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldSendClientMessageViaRestAndReturnMappedResponse() throws Exception {
        String payload = """
            {
              \"sessionId\": \"session-001\",
              \"authorName\": \"client1\",
              \"content\": \"Bonjour support\",
              \"fromClient\": true
            }
            """;

        mockMvc.perform(post("/api/chat/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sessionId").value("session-001"))
            .andExpect(jsonPath("$.authorName").value("client1"))
            .andExpect(jsonPath("$.type").value("CLIENT"))
            .andExpect(jsonPath("$.content").value("Bonjour support"));
    }

    @Test
    void shouldSendSupportMessageViaRest() throws Exception {
        String payload = """
            {
              \"sessionId\": \"session-001\",
              \"authorName\": \"support1\",
              \"content\": \"Bonjour client\",
              \"fromClient\": false
            }
            """;

        mockMvc.perform(post("/api/chat/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.type").value("SUPPORT"));
    }

    @Test
    void shouldRejectInvalidPayload() throws Exception {
        String payload = """
            {
              \"sessionId\": \"\",
              \"authorName\": \"\",
              \"content\": \"\"
            }
            """;

        mockMvc.perform(post("/api/chat/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void shouldReturnSessionHistory() throws Exception {
        String payload = """
            {
              \"sessionId\": \"session-history\",
              \"authorName\": \"client2\",
              \"content\": \"Message historique\",
              \"fromClient\": true
            }
            """;

        mockMvc.perform(post("/api/chat/send")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
            .andExpect(status().isOk());

        mockMvc.perform(get("/api/chat/{sessionId}/history", "session-history"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].sessionId").value("session-history"));
    }

    @Test
    void shouldReturnAllMessages() throws Exception {
        mockMvc.perform(get("/api/chat/all"))
            .andExpect(status().isOk());
    }
}
