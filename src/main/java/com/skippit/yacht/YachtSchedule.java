package com.skippit.yacht;

import com.skippit.common.BaseModel;
import com.skippit.location.Place;
import com.skippit.provider.OperatorBase;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_yacht_schedule")
public class YachtSchedule extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_yacht_schedule_generator")
    @SequenceGenerator(name = "skp_yacht_schedule_generator", sequenceName = "skp_yacht_schedule_seq")
    private Long id;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "yacht_fk")
    private Yacht yacht;

    private LocalDate validFrom;
    private LocalDate validTo;

    @ManyToOne
    @JoinColumn(name = "departure_fk")
    private Place departure;

    @ManyToOne
    @JoinColumn(name = "return_fk")
    private Place returnPoint;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "base_fk")
    private OperatorBase base;

    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private String timeZone;

    private Integer minNights;

    private boolean weeklyRates;

    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "skp_yacht_schedule_check_in_day", joinColumns = @JoinColumn(name = "schedule_fk"))
    @Enumerated(EnumType.STRING)
    @Column(name = "day")
    private Set<DayOfWeek> checkInDays = new HashSet<>();

    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "skp_yacht_schedule_check_out_day", joinColumns = @JoinColumn(name = "schedule_fk"))
    @Enumerated(EnumType.STRING)
    @Column(name = "day")
    private Set<DayOfWeek> checkOutDays = new HashSet<>();
}
