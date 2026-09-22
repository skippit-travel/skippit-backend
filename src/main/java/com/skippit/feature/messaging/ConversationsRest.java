package com.skippit.feature.messaging;

import com.skippit.service.file.storage.MediaUrls;

import com.skippit.dto.filters.PageFilters;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.utils.RepositoryUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.ZonedDateTime;

@RestController
@RequestMapping(value = "${skippit.rest.api-url}/conversations")
public class ConversationsRest {
    private final MediaUrls mediaUrls;


    private final MessagingService messagingService;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Constructor
     *
     * @param messagingService MessagingService
     * @param messagingTemplate SimpMessagingTemplate
     */
    @Autowired
    public ConversationsRest(MessagingService messagingService, SimpMessagingTemplate messagingTemplate, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.messagingService = messagingService;
        this.messagingTemplate = messagingTemplate;
    }

    @GetMapping
    public ResponseEntity<Page<ConversationDto>> getConversations(
            @CurrentUser AuthUser user,
            PageFilters pageFilters,
            @RequestParam(defaultValue = "updatedAt:DESC") String[] sort
    ) {
        Pageable pageable = PageRequest.of(
                pageFilters.getPage(),
                pageFilters.getSize(),
                RepositoryUtils.getOrderList(sort)
        );
        return ResponseEntity.ok(
            messagingService.getConversations(user.getId(), pageable)
                .map(mediaItem -> TransformConversation.toDto(mediaItem, mediaUrls))
        );
    }

    @GetMapping("/{conversationId}")
    public ResponseEntity<ConversationDto> getConversation(@CurrentUser AuthUser user, @PathVariable Long conversationId) {
        return messagingService.getConversation(conversationId, user.getId())
                .map(mediaItem -> TransformConversation.toDto(mediaItem, mediaUrls))
                .map(ResponseEntity::ok)
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{conversationId}/read")
    public ResponseEntity<Void> markConversationRead(@CurrentUser AuthUser user, @PathVariable Long conversationId) {
        int didUpdate = messagingService.markConversationRead(user.getId(), conversationId);

        // Send the updated message to the WebSocket topic, if any messages were updated
        if (didUpdate > 0) {
            messagingService.getConversation(conversationId, user.getId())
                .map(Conversation::getLastMessage)
                .map(mediaItem -> TransformMessage.toDto(mediaItem, mediaUrls))
                .ifPresent(message -> messagingTemplate.convertAndSend("/topic/conversations/" + conversationId + "/messages/updates", message));
        }

        return ResponseEntity.ok().build();
    }

    /**
     * Get messages for a conversation
     *
     * @param user AuthUser
     * @param conversationId Long
     * @param pageFilters PageFilters
     * @return ResponseEntity<Slice<MessageDto>>
     */
    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<Slice<MessageDto>> getMessagesForConversation(
            @CurrentUser AuthUser user,
            @PathVariable Long conversationId,
            PageFilters pageFilters,
            @RequestParam(value = "cursor", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            ZonedDateTime cursor
    ) {
        if (messagingService.getConversation(conversationId, user.getId()).isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        Pageable pagePageable = PageRequest.of(
        0,
            pageFilters.getSize(),
            RepositoryUtils.getOrderList(pageFilters.getSort())
        );

        if (cursor == null) {
            cursor = ZonedDateTime.now();
        }

        return ResponseEntity.ok(
            messagingService.getMessagesForConversation(conversationId, pagePageable, cursor)
                .map(mediaItem -> TransformMessage.toDto(mediaItem, mediaUrls))
        );
    }

    @PostMapping("/{conversationId}/messages")
    public ResponseEntity<Message> sendMessage(@CurrentUser AuthUser user, @PathVariable Long conversationId, @RequestBody Message message) {
        return messagingService.getConversation(conversationId, user.getId())
                .map(conversation -> {
                    message.setConversation(conversation);
                    return message;
                })
                .map(messagingService::save)
                .map(ResponseEntity::ok)
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{conversationId}/messages/{messageId}")
    public ResponseEntity<Message> getMessage(@CurrentUser AuthUser user, @PathVariable Long conversationId, @PathVariable Long messageId) {
        return messagingService.getMessage(conversationId, messageId, user.getId())
                .map(ResponseEntity::ok)
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{conversationId}/messages/{messageId}")
    public ResponseEntity<Void> deleteMessage(@CurrentUser AuthUser user, @PathVariable Long conversationId, @PathVariable Long messageId) {
        boolean isDeleted = messagingService.deleteMessage(conversationId, messageId, user.getId());
        if (isDeleted) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}