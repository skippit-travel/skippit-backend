package com.skippit.messaging;

import com.skippit.common.PageFilters;
import com.skippit.common.RepositoryUtils;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

import java.time.ZonedDateTime;

@RestController
@RequestMapping(value = "/api/conversations")
public class ConversationsRest {
    private final MessagingService messagingService;
    private final SimpMessagingTemplate messagingTemplate;

    public ConversationsRest(MessagingService messagingService, SimpMessagingTemplate messagingTemplate) {
        this.messagingService = messagingService;
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping
    public Page<ConversationResponse> getConversations(
            @CurrentUser AuthUser user,
            @Valid PageFilters pageFilters,
            @RequestParam(defaultValue = "updatedAt:DESC") String[] sort,
            @RequestParam(defaultValue = "en") Locale locale
    ) {
        Pageable pageable = PageRequest.of(
                pageFilters.getPage(),
                pageFilters.getSize(),
                RepositoryUtils.getOrderList(sort, "updatedAt")
        );
        return messagingService.getConversations(user.getId(), pageable, locale);
    }

    @GetMapping("/unread-count")
    public long getUnreadCount(@CurrentUser AuthUser user) {
        return messagingService.countUnreadConversations(user.getId());
    }

    @GetMapping("/{conversationId}")
    public ConversationResponse getConversation(@CurrentUser AuthUser user, @PathVariable Long conversationId, @RequestParam(defaultValue = "en") Locale locale) {
        return messagingService.getConversationResponse(conversationId, user.getId(), locale)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{conversationId}/read")
    public void markConversationRead(@CurrentUser AuthUser user, @PathVariable Long conversationId) {
        int didUpdate = messagingService.markConversationRead(user.getId(), conversationId);

        if (didUpdate > 0) {
            messagingService.getLastMessage(conversationId, user.getId())
                .ifPresent(message -> messagingTemplate.convertAndSend("/topic/conversations/" + conversationId + "/messages/updates", message));
        }
    }

    @GetMapping("/{conversationId}/messages")
    public Slice<MessageResponse> getMessagesForConversation(
            @CurrentUser AuthUser user,
            @PathVariable Long conversationId,
            @Valid PageFilters pageFilters,
            @RequestParam(value = "cursor", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            ZonedDateTime cursor
    ) {
        if (messagingService.getConversation(conversationId, user.getId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        Pageable pagePageable = PageRequest.of(
        0,
            pageFilters.getSize(),
            RepositoryUtils.getOrderList(pageFilters.getSort(), "insertedAt")
        );

        if (cursor == null) {
            cursor = ZonedDateTime.now();
        }

        return messagingService.getMessagesForConversation(conversationId, pagePageable, cursor);
    }

    @GetMapping("/{conversationId}/messages/{messageId}")
    public MessageResponse getMessage(@CurrentUser AuthUser user, @PathVariable Long conversationId, @PathVariable Long messageId) {
        return messagingService.getMessage(conversationId, messageId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{conversationId}/messages/{messageId}")
    public void deleteMessage(@CurrentUser AuthUser user, @PathVariable Long conversationId, @PathVariable Long messageId) {
        if (!messagingService.deleteMessage(conversationId, messageId, user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
