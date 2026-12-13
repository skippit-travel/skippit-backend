package com.skippit.messaging;

import com.skippit.booking.Booking;
import com.skippit.booking.BookingViews;
import com.skippit.booking.ConversationBookingResponse;
import com.skippit.storage.MediaUrls;
import com.skippit.user.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

@Service
@Transactional(propagation=Propagation.REQUIRED)
public class MessagingService {
    private static final Duration MAX_EMAILED_MESSAGE_AGE = Duration.ofDays(1);

    private final MediaUrls mediaUrls;
    private final BookingViews bookingViews;
    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;

    public MessagingService(MessageRepository messageRepository, ConversationRepository conversationRepository, MediaUrls mediaUrls, BookingViews bookingViews) {
        this.bookingViews = bookingViews;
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
    public Optional<ConversationResponse> getConversationResponse(Long conversationId, Long userId, Locale locale) {
        return getConversation(conversationId, userId)
                .map(conversation -> ConversationResponse.from(conversation,
                        bookingViews.forConversations(Collections.singletonList(conversation.getBooking()), userId, locale).apply(conversation.getBooking()), mediaUrls));
    }

    @Transactional(readOnly = true)
    public Optional<MessageResponse> getLastMessage(Long conversationId, Long userId) {
        return getConversation(conversationId, userId)
                .map(Conversation::getLastMessage)
                .map(message -> MessageResponse.from(message, mediaUrls));
    }

    @Transactional(readOnly = true)
    public Page<ConversationResponse> getConversations(Long userId, Pageable pageable, Locale locale) {
        Page<Conversation> conversations = conversationRepository.findAllByParticipant1IdOrParticipant2Id(userId, userId, pageable);
        Function<Booking, ConversationBookingResponse> bookings = bookingViews.forConversations(conversations.map(Conversation::getBooking).getContent(), userId, locale);
        return conversations.map(conversation -> ConversationResponse.from(conversation, bookings.apply(conversation.getBooking()), mediaUrls));
    }

    @Transactional(readOnly = true)
    public Optional<MessageResponse> getMessage(Long conversationId, Long messageId, Long userId) {
        return messageRepository.findByIdAndConversationId(messageId, conversationId)
                .filter(message -> message.getConversation().isParticipant(userId))
                .map(message -> MessageResponse.from(message, mediaUrls));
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

    @Transactional(readOnly = true)
    public long countUnreadConversations(Long userId) {
        return conversationRepository.countUnread(userId);
    }

    public List<UnreadMessageEmail> claimUnreadMessageEmails(Duration delay) {
        ZonedDateTime now = ZonedDateTime.now();
        return messageRepository.findFirstUnreadNotEmailed(now.minus(MAX_EMAILED_MESSAGE_AGE), now.minus(delay)).stream()
                .filter(message -> canBeEmailed(message.getConversation().otherParticipant(message.getSender())))
                .filter(message -> messageRepository.markEmailedIfUnread(message.getId(), now) > 0)
                .map(UnreadMessageEmail::from)
                .toList();
    }

    private boolean canBeEmailed(User user) {
        return !user.isNotActive() && user.getCredentials().findContactEmail().isPresent();
    }

    public boolean deleteMessage(Long conversationId, Long messageId, Long userId) {
        if (!messageRepository.existsByIdAndConversationIdAndSenderId(messageId, conversationId, userId)) {
            return false;
        }
        conversationRepository.replaceLastMessage(messageId);
        messageRepository.deleteById(messageId);
        return true;
    }
}
