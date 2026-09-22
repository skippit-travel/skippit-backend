package com.skippit.feature.messaging;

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
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ChatConnectTest {
    private final TokenProvider tokens = mock(TokenProvider.class);
    private final org.springframework.messaging.support.ChannelInterceptor interceptor = new WebSocketConfig(tokens).authInterceptor();

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "Bearer", "Basic abc", "bearer valid", "Bearer invalid"})
    void rejectsConnectWithoutAValidBearerToken(String authorization) {
        when(tokens.validateToken("invalid")).thenReturn(false);
        assertThatThrownBy(() -> interceptor.preSend(connect(authorization), mock(MessageChannel.class)))
                .isInstanceOf(MessageDeliveryException.class);
        verify(tokens, never()).getAuthentication(anyString());
    }

    @Test
    void acceptsAValidBearerToken() {
        var user = new UsernamePasswordAuthenticationToken("user", "");
        when(tokens.validateToken("valid")).thenReturn(true);
        when(tokens.getAuthentication("valid")).thenReturn(user);
        Message<?> result = interceptor.preSend(connect("Bearer valid"), mock(MessageChannel.class));
        assertThat(StompHeaderAccessor.wrap(result).getUser()).isEqualTo(user);
    }

    private static Message<byte[]> connect(String authorization) {
        var accessor = StompHeaderAccessor.create(StompCommand.CONNECT);
        if (authorization != null) accessor.addNativeHeader("Authorization", authorization);
        accessor.setLeaveMutable(true);
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }
}
