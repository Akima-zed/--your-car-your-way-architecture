package com.ycw.poc.presentation.controller;

import com.ycw.poc.application.service.ChatService;
import com.ycw.poc.domain.model.ChatMessage;
import com.ycw.poc.presentation.dto.ChatMessageRequest;
import com.ycw.poc.presentation.dto.ChatMessageResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Controleur WebSocket STOMP pour le chat en temps reel.
 *
 * Flux client -> support :
 *   Client envoie vers /app/chat.send
 *   -> diffuse sur /topic/chat.{sessionId}
 *
 * Flux support -> client :
 *   Support envoie vers /app/support.reply
 *   -> diffuse sur /topic/chat.{sessionId}
 *
 * REST complementaire (pour l'historique et les tests) :
 *   GET /api/chat/{sessionId}/history
 */
@Controller
public class ChatController {

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(ChatService chatService, SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Reception d'un message client via WebSocket.
     * Route STOMP : /app/chat.send
     * Diffusion sur : /topic/chat.{sessionId}
     */
    @MessageMapping("/chat.send")
    public void handleClientMessage(@Valid ChatMessageRequest request) {
        logger.info("Message client recu - session={} auteur={}", request.getSessionId(), request.getAuthorName());

        ChatMessage saved = request.isFromClient()
                ? chatService.clientSendsMessage(request.getSessionId(), request.getAuthorName(), request.getContent())
                : chatService.supportReplies(request.getSessionId(), request.getAuthorName(), request.getContent());

        ChatMessageResponse response = ChatMessageResponse.from(saved);
        messagingTemplate.convertAndSend("/topic/chat." + request.getSessionId(), response);

        logger.info("Message diffuse sur /topic/chat.{}", request.getSessionId());
    }

    /**
     * Reponse du support via WebSocket.
     * Route STOMP : /app/support.reply
     * Diffuse sur tous les abonnes du topic de la session.
     */
    @MessageMapping("/support.reply")
    public void handleSupportReply(@Valid ChatMessageRequest request) {
        logger.info("Reponse support - session={} agent={}", request.getSessionId(), request.getAuthorName());

        ChatMessage saved = chatService.supportReplies(
                request.getSessionId(), request.getAuthorName(), request.getContent());

        ChatMessageResponse response = ChatMessageResponse.from(saved);
        messagingTemplate.convertAndSend("/topic/chat." + request.getSessionId(), response);
    }

    /**
     * REST : envoyer un message (equivalent WebSocket pour tests curl/Postman).
     * POST /api/chat/send
     */
    @PostMapping("/api/chat/send")
    @ResponseBody
    public ChatMessageResponse sendViaRest(@Valid @RequestBody ChatMessageRequest request) {
        logger.info("Message REST - session={} auteur={}", request.getSessionId(), request.getAuthorName());
        ChatMessage saved = request.isFromClient()
                ? chatService.clientSendsMessage(request.getSessionId(), request.getAuthorName(), request.getContent())
                : chatService.supportReplies(request.getSessionId(), request.getAuthorName(), request.getContent());

        ChatMessageResponse response = ChatMessageResponse.from(saved);
        // diffusion WebSocket simultanee pour les clients connectes
        messagingTemplate.convertAndSend("/topic/chat." + request.getSessionId(), response);
        return response;
    }

    /**
     * REST : historique des messages d'une session (pour test et debug).
     * GET /api/chat/{sessionId}/history
     */
    @GetMapping("/api/chat/{sessionId}/history")
    @ResponseBody
    public List<ChatMessageResponse> getHistory(@PathVariable String sessionId) {
        return chatService.getSessionHistory(sessionId)
                .stream()
                .map(ChatMessageResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * REST : tous les messages (vue support globale).
     * GET /api/chat/all
     */
    @GetMapping("/api/chat/all")
    @ResponseBody
    public List<ChatMessageResponse> getAllMessages() {
        return chatService.getAllMessages()
                .stream()
                .map(ChatMessageResponse::from)
                .collect(Collectors.toList());
    }
}
