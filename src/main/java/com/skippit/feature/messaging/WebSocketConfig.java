package com.skippit.feature.messaging;

import com.skippit.security.model.AuthUser;
import com.skippit.security.model.jwt.TokenProvider;
import lombok.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private static final String BEARER_PREFIX = "Bearer ";
    private final Logger logger = LoggerFactory.getLogger(WebSocketConfig.class);
    private static final Pattern CONVERSATION_TOPIC = Pattern.compile("/topic/conversations/(\\d+)/messages(/updates)?");
    private final TokenProvider tokenProvider;
    private final MessagingService messagingService;

    /**
     * Constructor
     *
     * @param tokenProvider TokenProvider
     * @param messagingService MessagingService
     */
    @Autowired
    public WebSocketConfig(TokenProvider tokenProvider, @Lazy MessagingService messagingService) {
        this.tokenProvider = tokenProvider;
        this.messagingService = messagingService;
    }

    @Value("${skippit.messaging.websocket.allowed-origins}")
    private String[] allowedOrigins;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/chat").setAllowedOrigins(allowedOrigins);
        registry.addEndpoint("/chat")
                .setAllowedOrigins(allowedOrigins)
                .withSockJS();
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(authInterceptor());
    }

    /**
     * Authenticates the session on CONNECT (or its STOMP alias) with the bearer token, and
     * authorizes every later frame: SEND needs an authenticated session, SUBSCRIBE is allowed only
     * to the conversation topics of a conversation the user takes part in.
     */
    @Bean
    public ChannelInterceptor authInterceptor() {
        return new ChannelInterceptor() {

            @Override
            public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
                StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                StompCommand command = accessor == null ? null : accessor.getCommand();
                if (StompCommand.CONNECT.equals(command) || StompCommand.STOMP.equals(command)) {
                    accessor.setUser(authenticate(message, accessor.getFirstNativeHeader("Authorization")));
                }
                else if (StompCommand.SEND.equals(command)) {
                    userId(message, accessor);
                }
                else if (StompCommand.SUBSCRIBE.equals(command)) {
                    Long userId = userId(message, accessor);
                    Matcher topic = CONVERSATION_TOPIC.matcher(String.valueOf(accessor.getDestination()));
                    if (!topic.matches() || messagingService.getConversation(Long.valueOf(topic.group(1)), userId).isEmpty()) {
                        throw new MessageDeliveryException(message, "Subscription not allowed");
                    }
                }
                return message;
            }

            private Authentication authenticate(Message<?> message, String authorizationHeader) {
                if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
                    throw new MessageDeliveryException(message, "Missing chat bearer token");
                }
                String token = authorizationHeader.substring(BEARER_PREFIX.length());
                if (!tokenProvider.validateToken(token)) {
                    throw new MessageDeliveryException(message, "Invalid chat bearer token");
                }
                return tokenProvider.getAuthentication(token);
            }

            private Long userId(Message<?> message, StompHeaderAccessor accessor) {
                if (accessor.getUser() instanceof Authentication authentication && authentication.getPrincipal() instanceof AuthUser user) {
                    return user.getId();
                }
                throw new MessageDeliveryException(message, "Chat session is not authenticated");
            }
        };
    }
}
