package com.ycw.poc.domain.repository;

import com.ycw.poc.domain.model.ChatMessage;
import java.util.List;

/**
 * Port (interface) du repository de messages de chat.
 * Respecte l'inversion de dependances : la couche domaine ne connait pas
 * l'implementation technique (in-memory, BDD, etc.).
 */
public interface ChatMessageRepository {

    ChatMessage save(ChatMessage message);

    List<ChatMessage> findBySessionId(String sessionId);

    List<ChatMessage> findAll();
}
