package com.tnt.skipper.model.availability;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_availability_config",
    indexes = {
        @Index(columnList = "id", name = "availability_config_id_idx"),
        @Index(columnList = "account_fk", name = "availability_config_account_fk_idx")
    })
public class AvailabilityConfig extends BaseModel {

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
	@JoinColumn(name = "account_fk")
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	private Account account;

	@OneToMany(cascade = { CascadeType.ALL }, fetch = FetchType.LAZY, mappedBy = "availabilityConfig")
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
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
