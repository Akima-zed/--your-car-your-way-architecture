package com.ycw.poc.presentation.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ycw.poc.domain.model.ChatMessage;
import com.ycw.poc.domain.model.ChatMessage.MessageType;
import org.junit.jupiter.api.Test;

class ChatDtoMappingTest {

    @Test
    void shouldMapChatMessageToResponseDto() {
        ChatMessage message = new ChatMessage("session-001", "Alice", MessageType.CLIENT, "Bonjour");

        ChatMessageResponse response = ChatMessageResponse.from(message);

        assertThat(response.getId()).isEqualTo(message.getId());
        assertThat(response.getSessionId()).isEqualTo("session-001");
        assertThat(response.getAuthorName()).isEqualTo("Alice");
        assertThat(response.getType()).isEqualTo("CLIENT");
        assertThat(response.getContent()).isEqualTo("Bonjour");
        assertThat(response.getSentAt()).isNotNull();
    }

    @Test
    void shouldReadWriteChatMessageRequestFields() {
        ChatMessageRequest request = new ChatMessageRequest();

        request.setSessionId("session-009");
        request.setAuthorName("support1");
        request.setContent("reponse");
        request.setFromClient(false);

        assertThat(request.getSessionId()).isEqualTo("session-009");
        assertThat(request.getAuthorName()).isEqualTo("support1");
        assertThat(request.getContent()).isEqualTo("reponse");
        assertThat(request.isFromClient()).isFalse();
    }
}
