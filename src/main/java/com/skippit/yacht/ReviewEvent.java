package com.skippit.yacht;

import com.skippit.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_ownership_review_event")
public class ReviewEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_ownership_review_event_generator")
    @SequenceGenerator(name = "skp_ownership_review_event_generator", sequenceName = "skp_ownership_review_event_seq")
    private Long id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "review_fk")
    private OwnershipReview review;

    @Enumerated(EnumType.STRING)
    private ReviewAction action;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_fk")
    private User actor;

    private LocalDateTime at;

    private String reason;
}
