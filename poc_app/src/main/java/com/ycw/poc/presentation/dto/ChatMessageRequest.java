package com.ycw.poc.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO entrant - message envoye via WebSocket STOMP par un client ou le support.
 */
public class ChatMessageRequest {

    @NotBlank(message = "Le sessionId est obligatoire")
    private String sessionId;

    @NotBlank(message = "Le nom de l'auteur est obligatoire")
    @Size(max = 100, message = "Le nom ne peut pas depasser 100 caracteres")
    private String authorName;

    @NotBlank(message = "Le contenu est obligatoire")
    @Size(max = 2000, message = "Le message ne peut pas depasser 2000 caracteres")
    private String content;

    // true = message du client, false = reponse du support
    private boolean fromClient = true;

    public ChatMessageRequest() {}

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public boolean isFromClient() { return fromClient; }
    public void setFromClient(boolean fromClient) { this.fromClient = fromClient; }
}
