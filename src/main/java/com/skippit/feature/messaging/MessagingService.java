package com.skippit.feature.messaging;

import com.skippit.service.file.storage.MediaUrls;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.Optional;

@Service
@Transactional(propagation=Propagation.REQUIRED)
public class MessagingService {
    private final MediaUrls mediaUrls;
    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;

    public MessagingService(MessageRepository messageRepository, ConversationRepository conversationRepository, MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
    }

    public Page<Message> getMessagesForConversation(Long conversationId, Pageable pageable) {
        return messageRepository.findByConversationId(conversationId, pageable);
    }

    @Transactional(readOnly = true)
    public Slice<MessageResponse> getMessagesForConversation(Long conversationId, Pageable pagePageable, ZonedDateTime cursor) {
        return messageRepository.findAllByConversationIdWithCursor(conversationId, cursor, pagePageable)
                .map(message -> MessageResponse.from(message, mediaUrls));
    }

    public Optional<Conversation> getConversation(Long conversationId, Long userId) {
        return conversationRepository.getConversationByIdForUser(conversationId, userId, userId);
    }

    @Transactional(readOnly = true)
    public Optional<ConversationResponse> getConversationResponse(Long conversationId, Long userId) {
        return getConversation(conversationId, userId)
                .map(conversation -> ConversationResponse.from(conversation, mediaUrls));
    }

    @Transactional(readOnly = true)
    public Optional<MessageResponse> getLastMessage(Long conversationId, Long userId) {
        return getConversation(conversationId, userId)
                .map(Conversation::getLastMessage)
                .map(message -> MessageResponse.from(message, mediaUrls));
    }

    @Transactional(readOnly = true)
    public Page<ConversationResponse> getConversations(Long userId, Pageable pageable) {
        return conversationRepository.findAllByParticipant1IdOrParticipant2Id(userId, userId, pageable)
                .map(conversation -> ConversationResponse.from(conversation, mediaUrls));
    }

    @Transactional(readOnly = true)
    public Optional<MessageResponse> getMessage(Long conversationId, Long messageId, Long userId) {
        return messageRepository.findByIdAndConversationId(messageId, conversationId)
                .filter(message -> message.getConversation().isParticipant(userId))
                .map(message -> MessageResponse.from(message, mediaUrls));
    }

    public Optional<MessageResponse> addMessage(Long conversationId, Long userId, Message message) {
        return getConversation(conversationId, userId)
                .map(conversation -> {
                    message.setConversation(conversation);
                    return MessageResponse.from(save(message), mediaUrls);
                });
    }

    public Conversation save(Conversation conversation) {
        return conversationRepository.save(conversation);
    }

    public Message save(Message message) {
        return messageRepository.save(message);
    }

    public int markConversationRead(Long senderId, Long conversationId) {
        return messageRepository.markConversationMessagesRead(senderId, conversationId);
    }

    public boolean deleteMessage(Long conversationId, Long messageId, Long userId) {
        Optional<Message> messageOptional = messageRepository.findByIdAndConversationId(messageId, conversationId)
                .filter(message -> message.getConversation().isParticipant(userId));
        if (messageOptional.isPresent()) {
            messageRepository.delete(messageOptional.get());
            return true;
        }
        return false;
    }
}
