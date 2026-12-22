package com.skippit.push;

import com.skippit.booking.Booking;
import com.skippit.messaging.Conversation;
import com.skippit.user.User;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

@Component
public class PushNotifier {
    private static final Logger logger = LoggerFactory.getLogger(PushNotifier.class);
    private static final int MAX_BODY_LENGTH = 180;
    private static final int MAX_MESSAGES_PER_REQUEST = 100;

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final PushDeviceService pushDeviceService;
    private final RestClient restClient;

    public PushNotifier(PushDeviceService pushDeviceService, RestClient.Builder restClientBuilder, ExpoPushProperties properties) {
        this.pushDeviceService = pushDeviceService;
        this.restClient = restClientBuilder
                .baseUrl(properties.url())
                .requestFactory(ClientHttpRequestFactoryBuilder.detect().build(
                        HttpClientSettings.defaults().withTimeouts(Duration.ofSeconds(5), Duration.ofSeconds(15))))
                .defaultHeaders(headers -> {
                    if (StringUtils.hasText(properties.accessToken())) {
                        headers.setBearerAuth(properties.accessToken());
                    }
                })
                .build();
    }

    public void messageSent(User sender, Conversation conversation, String content) {
        User recipient = conversation.otherParticipant(sender);
        String senderName = sender.getUserDetails() == null ? null : sender.getUserDetails().getFirstName();
        ObjectNode data = JsonNodeFactory.instance.objectNode()
                .put("type", "message")
                .put("conversationId", conversation.getId());
        String body = content.length() > MAX_BODY_LENGTH
                ? content.substring(0, content.offsetByCodePoints(0, content.codePointCount(0, MAX_BODY_LENGTH - 1))) + "…"
                : content;
        sendAfterCommit(List.of(recipient.getId()), StringUtils.hasText(senderName) ? senderName : "New message", body, data);
    }

    public void bookingChanged(Booking booking, @Nullable Long actorId) {
        List<Long> parties = Stream.of(booking.getUser(), booking.getHost())
                .filter(Objects::nonNull)
                .map(User::getId)
                .filter(id -> !id.equals(actorId))
                .distinct()
                .toList();
        String title = switch (booking.getBookStatus()) {
            case APPROVAL_PENDING -> "New booking request";
            case APPROVED -> booking.getPaymentDueAt() != null ? "Booking waits for payment" : booking.isInstant() ? "Booking confirmed" : "Booking approved";
            case REJECTED -> "Booking rejected";
            case CANCELED -> "Booking canceled";
        };
        ObjectNode data = JsonNodeFactory.instance.objectNode()
                .put("type", "booking")
                .put("bookingId", booking.getId())
                .put("status", booking.getBookStatus().name());
        sendAfterCommit(parties, title, booking.getFrom() + " to " + booking.getTo(), data);
    }

    private void sendAfterCommit(List<Long> userIds, String title, String body, ObjectNode data) {
        if (userIds.isEmpty()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                executor.execute(() -> send(userIds, title, body, data));
            }
        });
    }

    private void send(List<Long> userIds, String title, String body, ObjectNode data) {
        for (Long userId : userIds) {
            try {
                List<String> tokens = pushDeviceService.tokensOf(userId);
                for (int from = 0; from < tokens.size(); from += MAX_MESSAGES_PER_REQUEST) {
                    deliver(userId, tokens.subList(from, Math.min(from + MAX_MESSAGES_PER_REQUEST, tokens.size())), title, body, data);
                }
            } catch (RuntimeException e) {
                logger.error("Could not send push notifications to user {}", userId, e);
            }
        }
    }

    private void deliver(Long userId, List<String> tokens, String title, String body, ObjectNode data) {
        ArrayNode messages = JsonNodeFactory.instance.arrayNode();
        tokens.forEach(token -> messages.addObject()
                .put("to", token)
                .put("title", title)
                .put("body", body)
                .put("sound", "default")
                .set("data", data));
        JsonNode response = restClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(messages)
                .retrieve()
                .body(JsonNode.class);

        JsonNode tickets = response == null ? JsonNodeFactory.instance.missingNode() : response.path("data");
        List<String> unregistered = new ArrayList<>();
        for (int i = 0; i < tokens.size(); i++) {
            JsonNode ticket = tickets.path(i);
            if ("error".equals(ticket.path("status").asString(null))) {
                String error = ticket.path("details").path("error").asString(null);
                logger.warn("Expo refused a push to user {}: {} {}", userId, error, ticket.path("message").asString(""));
                if ("DeviceNotRegistered".equals(error)) {
                    unregistered.add(tokens.get(i));
                }
            }
        }
        if (!unregistered.isEmpty()) {
            pushDeviceService.removeAll(unregistered);
        }
    }
}
