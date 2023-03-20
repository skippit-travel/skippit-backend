package com.tnt.skipper.model.user;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * @author TnT
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_refresh_token",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = "token")
    },
    indexes = {
        @Index(columnList = "token", name = "refresh_token_token_idx"),
        @Index(columnList = "user_fk", name = "refresh_token_user_fk_idx")
    })
public class RefreshToken {

    @Id
    @Column(nullable = false, updatable = false, unique = true, columnDefinition="TEXT")
    private String token;

    @Column(nullable = false)
    private Instant expiration;

    @ManyToOne
    @JoinColumn(name = "user_fk")
    private User user;
}
