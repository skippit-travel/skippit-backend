package com.tnt.skipper.model.availability;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Entity
@Table(
    name = "skp_availability_date",
    indexes = {
        @Index(columnList = "id", name = "availability_date_idx"),
        @Index(columnList = "availability_period_fk", name = "availability_date_availability_period_fk_idx")
    }
)
public class AvailabilityDate {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    @Column(name = "date")
    private LocalDate date;

    @ManyToOne
    @JoinColumn(name = "availability_period_fk")
    private AvailabilityPeriod availabilityPeriod;
}
