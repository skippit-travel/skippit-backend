package com.skippit.yacht;

import com.skippit.provider.ProviderConnection;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "skp_vessel_occupancy")
public class VesselOccupancy {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_vessel_occupancy_generator")
    @SequenceGenerator(name = "skp_vessel_occupancy_generator", sequenceName = "skp_vessel_occupancy_seq")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vessel_fk")
    private Vessel vessel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "connection_fk")
    private ProviderConnection connection;

    @Column(name = "date_from")
    private LocalDate from;

    @Column(name = "date_to")
    private LocalDate to;

    private String scope;
    private String externalId;
    private String kind;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private LocalDateTime optionExpiresAt;
    private LocalDateTime retrievedAt;
}
