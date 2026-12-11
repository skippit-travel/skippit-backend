package com.skippit.messaging;

import com.skippit.config.SkippitProperties;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Qualifier;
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
import org.springframework.scheduling.TaskScheduler;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String APP_PREFIX = "/app";
    private static final Pattern CONVERSATION_TOPIC = Pattern.compile("/topic/conversations/(\\d+)/messages(/updates)?");
    private static final long BROKER_PING_MS = 10_000;
    // Browsers run a hidden tab's timers once a minute, and the broker drops a client silent for 3 intervals: a shorter one would drop hidden tabs.
    private static final long CLIENT_PING_MS = 25_000;
    private final JwtDecoder jwtDecoder;
    private final JwtAuthenticationConverter jwtAuthenticationConverter;
    private final MessagingService messagingService;
    private final TaskScheduler heartbeatScheduler;
    private final String[] allowedOrigins;
    private final String[] allowedOriginPatterns;

    public WebSocketConfig(JwtDecoder jwtDecoder, JwtAuthenticationConverter jwtAuthenticationConverter,
                           @Lazy MessagingService messagingService, SkippitProperties skippitProperties,
                           @Lazy @Qualifier("messageBrokerTaskScheduler") TaskScheduler heartbeatScheduler) {
        this.jwtDecoder = jwtDecoder;
        this.jwtAuthenticationConverter = jwtAuthenticationConverter;
        this.messagingService = messagingService;
        this.heartbeatScheduler = heartbeatScheduler;
        this.allowedOrigins = skippitProperties.getMessaging().getWebsocket().getAllowedOrigins();
        this.allowedOriginPatterns = skippitProperties.getSecurity().getCors().isAllowAnyLocalhostPort()
                ? new String[] {SkippitProperties.Security.Cors.ANY_LOCALHOST_PORT}
                : new String[] {};
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic")
                .setHeartbeatValue(new long[] {BROKER_PING_MS, CLIENT_PING_MS})
                .setTaskScheduler(heartbeatScheduler);
        config.setApplicationDestinationPrefixes(APP_PREFIX);
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/chat").setAllowedOrigins(allowedOrigins).setAllowedOriginPatterns(allowedOriginPatterns);
        registry.addEndpoint("/chat")
                .setAllowedOrigins(allowedOrigins)
                .setAllowedOriginPatterns(allowedOriginPatterns)
                .withSockJS();
        // native apps send an Origin of the API's own address; chat authenticates with the CONNECT bearer token, never a cookie
        registry.addEndpoint("/chat/native").setAllowedOriginPatterns("*");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(authInterceptor());
    }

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
                else if (StompCommand.SEND.equals(command) || StompCommand.MESSAGE.equals(command)) {
                    userId(message, accessor);
                    if (!String.valueOf(accessor.getDestination()).startsWith(APP_PREFIX + "/")) {
                        throw new MessageDeliveryException(message, "Send not allowed");
                    }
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

            private AbstractAuthenticationToken authenticate(Message<?> message, String authorizationHeader) {
                if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
                    throw new MessageDeliveryException(message, "Missing chat bearer token");
                }
                try {
                    Jwt jwt = jwtDecoder.decode(authorizationHeader.substring(BEARER_PREFIX.length()));
                    return jwtAuthenticationConverter.convert(jwt);
                } catch (JwtException e) {
                    throw new MessageDeliveryException(message, "Invalid chat bearer token", e);
                }
            }

            private Long userId(Message<?> message, StompHeaderAccessor accessor) {
                if (accessor.getUser() instanceof JwtAuthenticationToken authentication) {
                    return Long.valueOf(authentication.getToken().getId());
                }
                throw new MessageDeliveryException(message, "Chat session is not authenticated");
            }
        };
    }
}
