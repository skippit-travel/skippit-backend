package com.tnt.skipper.model.availability;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.base.Status;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.time.LocalDate;

/**
 *
 * @author TnT
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "skp_availability_item",
		indexes = {
				@Index(columnList = "id", name = "availability_item_id_idx"),
				@Index(columnList = "availability_fk", name = "availability_item_availability_fk_idx")
		})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@org.hibernate.annotations.Parameter(name = "sequence_name", value = "availability_item_id_seq"),
				@org.hibernate.annotations.Parameter(name = "initial_value", value = "1"),
				@org.hibernate.annotations.Parameter(name = "increment_size", value = "1")
		}
)
public class AvailabilityItem extends BaseModel {

	@Column(name = "date")
	private LocalDate date;

	@ManyToOne
	@JoinColumn(name = "availability_fk")
	private Availability availability;

	/**
	 *
	 * Constructor
	 *
	 */
	public AvailabilityItem() {
		this.setStatus(Status.AVAILABLE);
	}
}
