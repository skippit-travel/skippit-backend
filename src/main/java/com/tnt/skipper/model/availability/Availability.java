package com.tnt.skipper.model.availability;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Where;

import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_availability",
    indexes = {
        @Index(columnList = "id", name = "availability_id_idx"),
        @Index(columnList = "availability_config_fk", name = "availability_availability_config_fk_idx")
    })
public class Availability extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

	@Column(name = "date_from")
	private LocalDate from;

	@Column(name = "date_to")
	private LocalDate to;

	@Column(name = "eurocents")
	private Long eurocents;

	@ManyToOne
	@JoinColumn(name = "availability_config_fk")
	private AvailabilityConfig availabilityConfig;

	@OneToMany(cascade = { CascadeType.ALL }, fetch = FetchType.LAZY, mappedBy = "availability")
	@Where(clause = "status = 'AVAILABLE' AND date::date >= CURRENT_DATE")
	@OrderBy(value = "date ASC")
    @ToString.Exclude
    private List<AvailabilityItem> items;
}
