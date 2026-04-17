package com.ycw.poc.infrastructure.repository;

import com.ycw.poc.domain.model.ChatMessage;
import com.ycw.poc.domain.repository.ChatMessageRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Implementation in-memory du repository ChatMessage.
 * CopyOnWriteArrayList garantit la thread-safety pour les acces WebSocket concurrents.
 * Dans une version de production, cette classe serait remplacee par une implementation JPA/BDD.
 */
@Repository
public class InMemoryChatMessageRepository implements ChatMessageRepository {

    private final List<ChatMessage> store = new CopyOnWriteArrayList<>();

    @Override
    public ChatMessage save(ChatMessage message) {
        store.add(message);
        return message;
    }

    @Override
    public List<ChatMessage> findBySessionId(String sessionId) {
        return store.stream()
                .filter(m -> m.getSessionId().equals(sessionId))
                .collect(Collectors.toList());
    }

    @Override
    public List<ChatMessage> findAll() {
        return new ArrayList<>(store);
    }
}
