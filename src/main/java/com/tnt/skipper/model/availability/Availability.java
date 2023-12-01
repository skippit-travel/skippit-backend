package com.tnt.skipper.model.availability;

import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@Entity
@Table(name = "skp_availability",
    indexes = {
        @Index(columnList = "id", name = "availability_id_idx"),
        @Index(columnList = "crew_fk", name = "availability_crew_fk_idx")
    })
public class Availability extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

	@Column(name = "min_days")
	private Integer minDays;

	@Column(name = "max_days")
	private Integer maxDays;

	@Column(name = "require_approval")
	private Boolean requireApproval = Boolean.FALSE;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "crew_fk")
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Crew crew;

	@OneToMany(cascade = { CascadeType.ALL }, fetch = FetchType.LAZY, mappedBy = "availability")
	private Set<AvailabilityPeriod> availabilityPeriods = new HashSet<>();

	public List<AvailabilityPeriod> getAvailabilityPeriods() {
		return availabilityPeriods
                .stream()
                // Sort availability periods in ascending order, by each period's min date
                .sorted(Comparator.comparing(AvailabilityPeriod::getMinDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
	}
}
