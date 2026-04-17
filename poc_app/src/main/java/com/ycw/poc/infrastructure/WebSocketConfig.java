package com.ycw.poc.infrastructure;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * Configuration WebSocket STOMP pour le chat en temps reel.
 *
 * Architecture :
 *   - Endpoint de connexion : /ws (avec fallback SockJS)
 *   - Prefix application : /app  (routes controleur)
 *   - Prefix topics :      /topic (diffusion abonnes)
 *
 * Justification technique :
 *   STOMP over WebSocket est le standard pour les applis Spring Boot temps reel.
 *   SockJS assure la compatibilite avec les navigateurs sans support WebSocket natif.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Broker simple en memoire - en production utiliser RabbitMQ ou ActiveMQ
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
