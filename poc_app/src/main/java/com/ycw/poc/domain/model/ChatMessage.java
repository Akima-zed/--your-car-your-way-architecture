package com.ycw.poc.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Modele metier representant un message de chat.
 * Un client peut envoyer un message au support ; le support peut repondre.
 */
public class ChatMessage {

    public enum MessageType {
        CLIENT,   // message envoye par le client
        SUPPORT,  // reponse du support
        SYSTEM    // notification systeme (connexion, deconnexion)
    }

    private final String id;
    private final String sessionId;
    private final String authorName;
    private final MessageType type;
    private final String content;
    private final LocalDateTime sentAt;

    public ChatMessage(String sessionId, String authorName, MessageType type, String content) {
        this.id = UUID.randomUUID().toString();
        this.sessionId = sessionId;
        this.authorName = authorName;
        this.type = type;
        this.content = content;
        this.sentAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getSessionId() { return sessionId; }
    public String getAuthorName() { return authorName; }
    public MessageType getType() { return type; }
    public String getContent() { return content; }
    public LocalDateTime getSentAt() { return sentAt; }
}
