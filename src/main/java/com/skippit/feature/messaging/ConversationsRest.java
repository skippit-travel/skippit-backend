package com.skippit.feature.messaging;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.filters.PageFilters;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.utils.RepositoryUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.ZonedDateTime;

@RestController
@RequestMapping(value = "/api/conversations")
public class ConversationsRest {
    private final MediaUrls mediaUrls;

    private final MessagingService messagingService;
    private final SimpMessagingTemplate messagingTemplate;

    public ConversationsRest(MessagingService messagingService, SimpMessagingTemplate messagingTemplate, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.messagingService = messagingService;
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping
    public Page<ConversationResponse> getConversations(
            @CurrentUser AuthUser user,
            PageFilters pageFilters,
            @RequestParam(defaultValue = "updatedAt:DESC") String[] sort
    ) {
        Pageable pageable = PageRequest.of(
                pageFilters.getPage(),
                pageFilters.getSize(),
                RepositoryUtils.getOrderList(sort)
        );
        return messagingService.getConversations(user.getId(), pageable)
                .map(mediaItem -> ConversationResponse.from(mediaItem, mediaUrls));
    }

    @GetMapping("/{conversationId}")
    public ConversationResponse getConversation(@CurrentUser AuthUser user, @PathVariable Long conversationId) {
        return messagingService.getConversation(conversationId, user.getId())
                .map(mediaItem -> ConversationResponse.from(mediaItem, mediaUrls))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{conversationId}/read")
    public void markConversationRead(@CurrentUser AuthUser user, @PathVariable Long conversationId) {
        int didUpdate = messagingService.markConversationRead(user.getId(), conversationId);

        if (didUpdate > 0) {
            messagingService.getConversation(conversationId, user.getId())
                .map(Conversation::getLastMessage)
                .map(mediaItem -> MessageResponse.from(mediaItem, mediaUrls))
                .ifPresent(message -> messagingTemplate.convertAndSend("/topic/conversations/" + conversationId + "/messages/updates", message));
        }
    }

    @GetMapping("/{conversationId}/messages")
    public Slice<MessageResponse> getMessagesForConversation(
            @CurrentUser AuthUser user,
            @PathVariable Long conversationId,
            PageFilters pageFilters,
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
            RepositoryUtils.getOrderList(pageFilters.getSort())
        );

        if (cursor == null) {
            cursor = ZonedDateTime.now();
        }

        return messagingService.getMessagesForConversation(conversationId, pagePageable, cursor)
                .map(mediaItem -> MessageResponse.from(mediaItem, mediaUrls));
    }

    @PostMapping("/{conversationId}/messages")
    public Message sendMessage(@CurrentUser AuthUser user, @PathVariable Long conversationId, @RequestBody Message message) {
        return messagingService.getConversation(conversationId, user.getId())
                .map(conversation -> {
                    message.setConversation(conversation);
                    return message;
                })
                .map(messagingService::save)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{conversationId}/messages/{messageId}")
    public Message getMessage(@CurrentUser AuthUser user, @PathVariable Long conversationId, @PathVariable Long messageId) {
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
