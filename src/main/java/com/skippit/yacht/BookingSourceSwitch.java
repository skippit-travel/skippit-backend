package com.skippit.yacht;

import com.skippit.provider.ProviderConnection;
import com.skippit.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "skp_booking_source_switch")
public class BookingSourceSwitch {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_booking_source_switch_generator")
    @SequenceGenerator(name = "skp_booking_source_switch_generator", sequenceName = "skp_booking_source_switch_seq")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "yacht_fk")
    private Yacht yacht;

    private Integer version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_connection_fk")
    private ProviderConnection from;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_connection_fk")
    private ProviderConnection to;

    private LocalDateTime switchedAt;

    @Enumerated(EnumType.STRING)
    private OldChannel oldChannel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acknowledged_by_fk")
    private User acknowledgedBy;

    private LocalDateTime acknowledgedAt;
}
