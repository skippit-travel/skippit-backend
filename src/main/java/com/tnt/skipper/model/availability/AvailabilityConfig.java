package com.tnt.skipper.model.availability;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.base.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "skpr_availability_config",
		indexes = {
				@Index(columnList = "id", name = "skpr_availability_config_id_idx"),
				@Index(columnList = "account_fk", name = "skpr_availability_config_account_fk_idx")
		})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "skpr_availability_config_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class AvailabilityConfig extends BaseModel {

	@Column(name = "min_days")
	private Integer minDays;

	@Column(name = "max_days")
	private Integer maxDays;

	@Column(name = "require_approval")
	private Boolean requireApproval = Boolean.FALSE;

	@ManyToOne
	@JoinColumn(name = "account_fk")
	private BusinessAccount account;

	@OneToMany(cascade = { CascadeType.ALL }, fetch = FetchType.LAZY, mappedBy = "availabilityConfig")
//	@Where(clause = "status = 'AVAILABLE'")
//	@OrderBy(value = "date ASC")
	private List<Availability> availabilities;
}
