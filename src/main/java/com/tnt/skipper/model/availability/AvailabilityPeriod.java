package com.tnt.skipper.model.availability;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Entity
//@Table(name = "skp_availability_period",
//    indexes = {
//        @Index(columnList = "id", name = "availability_period_id_idx"),
//        @Index(columnList = "availability_fk", name = "availability_period_availability_fk_idx")
//    })
public abstract class AvailabilityPeriod extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

	@Column(name = "amount")
	private Long amount;

	@ManyToOne
	@JoinColumn(name = "availability_fk")
	private Availability availability;

    @OneToMany(cascade = { CascadeType.ALL }, fetch = FetchType.LAZY, mappedBy = "availabilityPeriod")
    private Set<AvailabilityDate> dates = new HashSet<>();

    public Set<AvailabilityDate> getAvailabilityDates() {
        return dates;
    }

    public Set<LocalDate> getDates() {
        return dates.stream()
                .map(AvailabilityDate::getDate)
                .sorted(Comparator.nullsLast(Comparator.naturalOrder()))
                .collect(Collectors.toSet());
    }

    public LocalDate getMinDate() {
        return Optional.ofNullable(dates)
                .stream()
                .flatMap(Collection::stream)
                .map(AvailabilityDate::getDate)
                .min(Comparator.naturalOrder())
                .orElse(null);
    }
}
