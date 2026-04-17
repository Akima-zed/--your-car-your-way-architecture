package com.ycw.poc.application.service;

import com.ycw.poc.domain.model.ChatMessage;
import com.ycw.poc.domain.model.ChatMessage.MessageType;
import com.ycw.poc.infrastructure.repository.InMemoryChatMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests unitaires du service de chat.
 * Verifie les cas d'usage principaux sans Spring context.
 */
class ChatServiceTest {

    private ChatService chatService;

    @BeforeEach
    void setUp() {
        chatService = new ChatService(new InMemoryChatMessageRepository());
    }

    @Test
    @DisplayName("Un client peut envoyer un message au support")
    void clientSendsMessage_shouldSaveAndReturnMessage() {
        ChatMessage result = chatService.clientSendsMessage("session-001", "Alice", "Bonjour, j'ai besoin d'aide.");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotBlank();
        assertThat(result.getSessionId()).isEqualTo("session-001");
        assertThat(result.getAuthorName()).isEqualTo("Alice");
        assertThat(result.getType()).isEqualTo(MessageType.CLIENT);
        assertThat(result.getContent()).isEqualTo("Bonjour, j'ai besoin d'aide.");
        assertThat(result.getSentAt()).isNotNull();
    }

    @Test
    @DisplayName("Le support peut repondre au client")
    void supportReplies_shouldSaveWithSupportType() {
        ChatMessage result = chatService.supportReplies("session-001", "Agent YCW", "Bonjour ! Comment puis-je vous aider ?");

        assertThat(result.getType()).isEqualTo(MessageType.SUPPORT);
        assertThat(result.getAuthorName()).isEqualTo("Agent YCW");
    }

    @Test
    @DisplayName("L'historique retourne les messages dans l'ordre d'envoi")
    void getSessionHistory_shouldReturnMessagesForSession() {
        chatService.clientSendsMessage("session-001", "Alice", "Message 1");
        chatService.supportReplies("session-001", "Agent", "Reponse 1");
        chatService.clientSendsMessage("session-002", "Bob", "Autre session");

        List<ChatMessage> history = chatService.getSessionHistory("session-001");

        assertThat(history).hasSize(2);
        assertThat(history.get(0).getContent()).isEqualTo("Message 1");
        assertThat(history.get(1).getContent()).isEqualTo("Reponse 1");
    }

    @Test
    @DisplayName("Un message vide est refuse")
    void clientSendsMessage_withBlankContent_shouldThrow() {
        assertThatThrownBy(() -> chatService.clientSendsMessage("session-001", "Alice", "  "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("vide");
    }

    @Test
    @DisplayName("L'historique est vide pour une session inconnue")
    void getSessionHistory_unknownSession_shouldReturnEmpty() {
        List<ChatMessage> history = chatService.getSessionHistory("session-inconnu");
        assertThat(history).isEmpty();
    }

    @Test
    @DisplayName("Les messages de sessions differentes ne se melangent pas")
    void getSessionHistory_shouldIsolateBySession() {
        chatService.clientSendsMessage("session-A", "Alice", "Message A");
        chatService.clientSendsMessage("session-B", "Bob", "Message B");

        assertThat(chatService.getSessionHistory("session-A")).hasSize(1);
        assertThat(chatService.getSessionHistory("session-B")).hasSize(1);
    }
}
