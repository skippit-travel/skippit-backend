package com.skippit.provider;

import com.skippit.common.BaseModel;
import com.skippit.common.Status;
import com.skippit.user.User;
import jakarta.persistence.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "skp_provider_grant")
public class ProviderGrant extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_provider_grant_generator")
    @SequenceGenerator(name = "skp_provider_grant_generator", sequenceName = "skp_provider_grant_seq")
    private Long id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_fk")
    private User owner;

    @Enumerated(EnumType.STRING)
    private ProviderType provider;

    private String account;

    private String note;

    @Enumerated(EnumType.STRING)
    private GrantState state;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "connection_fk")
    private ProviderConnection connection;

    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "skp_provider_grant_vessel", joinColumns = @JoinColumn(name = "grant_fk"))
    private Set<GrantedVessel> vessels = new HashSet<>();

    private boolean canImport;
    private boolean canSync;
    private boolean canBook;
    private boolean presentation;
    private boolean calendar;

    private String reason;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "decided_by_fk")
    private User decidedBy;

    private LocalDateTime decidedAt;

    private LocalDateTime consentedAt;

    public boolean isUsable() {
        return state == GrantState.GRANTED && consentedAt != null && connection.getStatus() == Status.ACTIVE;
    }

    public boolean covers(String scope, String key) {
        return vessels.contains(new GrantedVessel(scope, key));
    }

    public boolean permitsOnce() {
        return canImport && connection.isCanImport();
    }

    public boolean permitsSync() {
        return canSync && connection.isCanSync();
    }

    public boolean permitsBooking() {
        return canBook && calendar && permitsSync() && connection.usableForBooking();
    }
}
