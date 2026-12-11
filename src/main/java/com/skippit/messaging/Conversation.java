package com.skippit.messaging;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.booking.Booking;
import com.skippit.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(
    name = "msg_conversation",
    indexes = {
        @Index(columnList = "id", name = "msg_conversation_id_idx"),
        @Index(columnList = "participant1_fk", name = "msg_conversation_participant1_fk_idx"),
        @Index(columnList = "participant2_fk", name = "msg_conversation_participant2_fk_idx"),
        @Index(columnList = "last_message_fk", name = "msg_conversation_last_message_fk_idx")
})
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@EntityListeners(AuditingEntityListener.class)
public class Conversation implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "participant1_fk")
    private User participant1;

    @ManyToOne
    @JoinColumn(name = "participant2_fk")
    private User participant2;

    @ManyToOne
    @JoinColumn(name = "last_message_fk")
    private Message lastMessage;

    @OrderBy("insertedAt DESC")
    @OneToMany(mappedBy = "conversation", fetch = FetchType.LAZY)
    private List<Message> messages;

    @JsonIgnore
    @CreatedDate
    @Column(name = "inserted_at", updatable = false)
    protected LocalDateTime insertedAt;

    @JsonIgnore
    @LastModifiedDate
    @Column(name = "updated_at")
    protected LocalDateTime updatedAt;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToOne(mappedBy = "conversation")
    private Booking booking;

    public boolean isParticipant(Long userId) {
        return participant1.getId().equals(userId) || participant2.getId().equals(userId);
    }

    public User otherParticipant(User user) {
        return participant1.getId().equals(user.getId()) ? participant2 : participant1;
    }

    public static Conversation create(User participant1, User participant2) {
        return Conversation.builder()
                .participant1(participant1)
                .participant2(participant2)
                .build();
    }
}
