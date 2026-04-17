package com.ycw.poc.presentation.dto;

import com.ycw.poc.domain.model.ChatMessage;
import java.time.LocalDateTime;

/**
 * DTO sortant - representation JSON d'un message de chat.
 */
public class ChatMessageResponse {

    private String id;
    private String sessionId;
    private String authorName;
    private String type;
    private String content;
    private LocalDateTime sentAt;

    public static ChatMessageResponse from(ChatMessage message) {
        ChatMessageResponse dto = new ChatMessageResponse();
        dto.id = message.getId();
        dto.sessionId = message.getSessionId();
        dto.authorName = message.getAuthorName();
        dto.type = message.getType().name();
        dto.content = message.getContent();
        dto.sentAt = message.getSentAt();
        return dto;
    }

    public String getId() { return id; }
    public String getSessionId() { return sessionId; }
    public String getAuthorName() { return authorName; }
    public String getType() { return type; }
    public String getContent() { return content; }
    public LocalDateTime getSentAt() { return sentAt; }
}
