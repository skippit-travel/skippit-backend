package com.tnt.skipper.model.availability;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.base.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@Data
@ToString(exclude = { "account" })
@EqualsAndHashCode(callSuper = true, exclude = { "account" })
@Entity
@Table(name = "skp_availability_config",
		indexes = {
				@Index(columnList = "id", name = "availability_config_id_idx"),
				@Index(columnList = "account_fk", name = "availability_config_account_fk_idx")
		})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "availability_config_id_seq"),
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

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "account_fk")
	private Account account;

	@OneToMany(cascade = { CascadeType.ALL }, fetch = FetchType.LAZY, mappedBy = "availabilityConfig")
//	@Where(clause = "items IS NOT EMPTY")
	private List<Availability> availabilities;

	public List<Availability> getAvailabilities() {
		return availabilities
				.stream()
				// Do not return availabilities with empty items list
				.filter(availability -> !availability.getItems().isEmpty())
				.collect(Collectors.toList());
	}
}
