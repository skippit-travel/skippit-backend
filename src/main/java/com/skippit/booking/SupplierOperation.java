package com.skippit.booking;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_supplier_operation")
public class SupplierOperation {
    public enum Kind { HOLD, CAPTURE, CONFIRM, RELEASE, COMPANION_CAPTURE }

    public enum State { PENDING, SUCCEEDED, FAILED, UNKNOWN }

    @Id
    private UUID id;

    private LocalDateTime insertedAt;

    private LocalDateTime updatedAt;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_fk")
    private Booking booking;

    @Enumerated(EnumType.STRING)
    private Kind kind;

    @Enumerated(EnumType.STRING)
    private State state;

    private int attempts;

    private String detail;
}
