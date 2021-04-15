package com.tnt.skipper.model.availability;

import com.tnt.skipper.model.base.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "skp_availability",
		indexes = {
				@Index(columnList = "id", name = "availability_id_idx"),
				@Index(columnList = "availability_config_fk", name = "availability_availability_config_fk_idx")
		})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "availability_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class Availability extends BaseModel {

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
	private List<AvailabilityItem> items;
}
