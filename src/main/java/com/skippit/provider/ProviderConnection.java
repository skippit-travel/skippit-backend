package com.skippit.provider;

import com.skippit.common.BaseModel;
import com.skippit.common.Status;
import com.skippit.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_provider_connection")
public class ProviderConnection extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_provider_connection_generator")
    @SequenceGenerator(name = "skp_provider_connection_generator", sequenceName = "skp_provider_connection_seq")
    private Long id;

    @Enumerated(EnumType.STRING)
    private ProviderType provider;

    private String name;

    private String account;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_fk")
    private User owner;

    private boolean canImport;
    private boolean canSync;
    private boolean canBook;

    private String failure;
    private LocalDateTime failedAt;
    private LocalDateTime readAt;

    public boolean usableForBooking() {
        return getStatus() == Status.ACTIVE && canBook && failure == null;
    }

    public boolean readCalendarSince(LocalDateTime moment) {
        return failure == null && readAt != null && readAt.isAfter(moment);
    }
}
