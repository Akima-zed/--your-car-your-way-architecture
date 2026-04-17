package com.ycw.poc.application.service;

import com.ycw.poc.domain.model.ChatMessage;
import com.ycw.poc.domain.model.ChatMessage.MessageType;
import com.ycw.poc.domain.repository.ChatMessageRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service applicatif du chat.
 * Orchestre les cas d'usage : envoi de message client, reponse du support,
 * recuperation de l'historique.
 */
@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;

    public ChatService(ChatMessageRepository chatMessageRepository) {
        this.chatMessageRepository = chatMessageRepository;
    }

    /**
     * Enregistre un message envoye par un client au support.
     */
    public ChatMessage clientSendsMessage(String sessionId, String clientName, String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Le contenu du message ne peut pas etre vide.");
        }
        ChatMessage message = new ChatMessage(sessionId, clientName, MessageType.CLIENT, content);
        return chatMessageRepository.save(message);
    }

    /**
     * Enregistre une reponse du support vers le client.
     */
    public ChatMessage supportReplies(String sessionId, String agentName, String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("La reponse du support ne peut pas etre vide.");
        }
        ChatMessage message = new ChatMessage(sessionId, agentName, MessageType.SUPPORT, content);
        return chatMessageRepository.save(message);
    }

    /**
     * Retourne l'historique complet d'une session de chat.
     */
    public List<ChatMessage> getSessionHistory(String sessionId) {
        return chatMessageRepository.findBySessionId(sessionId);
    }

    /**
     * Retourne tous les messages (vue support - toutes les sessions).
     */
    public List<ChatMessage> getAllMessages() {
        return chatMessageRepository.findAll();
    }
}
