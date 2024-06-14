package com.tnt.skipper.feature.messaging;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.model.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.ZonedDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(
    name = "msg_message",
    indexes = {
        @Index(columnList = "id", name = "msg_message_id_idx"),
        @Index(columnList = "sender_fk", name = "msg_message_sender_fk_idx"),
        @Index(columnList = "conversation_fk", name = "msg_message_conversation_fk_idx")
})
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@EntityListeners(AuditingEntityListener.class)
public class Message implements Serializable {

    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Enumerated(EnumType.STRING)
    private MessageStatus status;

    @ManyToOne
    @JoinColumn(name = "sender_fk")
    private User sender;

    @ManyToOne
    @JoinColumn(name = "conversation_fk")
    private Conversation conversation;

    @Column(columnDefinition = "TEXT")
    private String content;

    @JsonIgnore
//    @CreatedDate
    @Column(name = "inserted_at", updatable = false)
    protected ZonedDateTime insertedAt;

    public static Message create(User sender, Conversation conversation, String content) {
        return Message.builder()
                .insertedAt(ZonedDateTime.now())
                .sender(sender)
                .conversation(conversation)
                .content(content)
                .status(MessageStatus.SENT)
                .build();
    }
}