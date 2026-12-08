package com.skippit.feature.messaging;

import com.skippit.config.SkippitProperties;
import com.skippit.security.model.AuthUser;
import com.skippit.security.model.jwt.TokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ChatConnectTest {
    private final TokenProvider tokens = mock(TokenProvider.class);
    private final MessagingService messaging = mock(MessagingService.class);
    private final ChannelInterceptor interceptor = new WebSocketConfig(tokens, messaging, new SkippitProperties()).authInterceptor();
    private final UsernamePasswordAuthenticationToken user = new UsernamePasswordAuthenticationToken(
            AuthUser.builder().id(7L).username("user").authorities(List.of()).build(), "");

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "Bearer", "Basic abc", "bearer valid", "Bearer invalid"})
    void rejectsConnectWithoutAValidBearerToken(String authorization) {
        when(tokens.validateToken("invalid")).thenReturn(false);
        for (StompCommand command : List.of(StompCommand.CONNECT, StompCommand.STOMP)) {
            assertThatThrownBy(() -> send(frame(command, authorization, null, null)))
                    .isInstanceOf(MessageDeliveryException.class);
        }
        verify(tokens, never()).getAuthentication(anyString());
    }

    @Test
    void connectAndStompFramesAuthenticateTheSession() {
        when(tokens.validateToken("valid")).thenReturn(true);
        when(tokens.getAuthentication("valid")).thenReturn(user);
        for (StompCommand command : List.of(StompCommand.CONNECT, StompCommand.STOMP)) {
            Message<?> result = send(frame(command, "Bearer valid", null, null));
            assertThat(StompHeaderAccessor.wrap(result).getUser()).isEqualTo(user);
        }
    }

    @Test
    void participantsSubscribeToTheirConversation() {
        when(messaging.getConversation(900L, 7L)).thenReturn(Optional.of(new Conversation()));
        send(frame(StompCommand.SUBSCRIBE, null, user, "/topic/conversations/900/messages"));
        send(frame(StompCommand.SUBSCRIBE, null, user, "/topic/conversations/900/messages/updates"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/topic/conversations/901/messages", "/topic/conversations/901/messages/updates",
            "/topic/conversations", "/topic/conversations/900/other", "/topic/other", "/topic/conversations/x/messages"})
    void refusesOtherSubscriptions(String destination) {
        when(messaging.getConversation(900L, 7L)).thenReturn(Optional.of(new Conversation()));
        when(messaging.getConversation(901L, 7L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> send(frame(StompCommand.SUBSCRIBE, null, user, destination)))
                .isInstanceOf(MessageDeliveryException.class);
    }

    @Test
    void unauthenticatedSessionsCanNeitherSubscribeNorSend() {
        assertThatThrownBy(() -> send(frame(StompCommand.SUBSCRIBE, null, null, "/topic/conversations/900/messages")))
                .isInstanceOf(MessageDeliveryException.class);
        assertThatThrownBy(() -> send(frame(StompCommand.SEND, null, null, "/app/chat/900")))
                .isInstanceOf(MessageDeliveryException.class);
        verifyNoInteractions(messaging);
    }

    private Message<?> send(Message<byte[]> message) {
        return interceptor.preSend(message, mock(MessageChannel.class));
    }

    private static Message<byte[]> frame(StompCommand command, String authorization, UsernamePasswordAuthenticationToken session, String destination) {
        var accessor = StompHeaderAccessor.create(command);
        if (authorization != null) accessor.addNativeHeader("Authorization", authorization);
        if (session != null) accessor.setUser(session);
        if (destination != null) accessor.setDestination(destination);
        accessor.setLeaveMutable(true);
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }
}
