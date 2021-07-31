package com.tnt.skipper.model.payments;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.user.User;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "skp_payout_option", indexes = {
		@Index(columnList = "id", name = "payout_option_id_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@org.hibernate.annotations.Parameter(name = "sequence_name", value = "payout_id_seq"),
				@org.hibernate.annotations.Parameter(name = "initial_value", value = "1"),
				@org.hibernate.annotations.Parameter(name = "increment_size", value = "1")
		}
)
public class PayoutOption extends BaseModel {

	@Column(name = "type")
	@Enumerated(EnumType.STRING)
	private PayoutType type;

	@Column(name = "holder_name")
	private String holderName;

	@Column(name = "bank_name")
	private String bankName;

	@Column(name = "swift")
	private String swift;

	@Column(name = "iban")
	private String iban;

	@ManyToOne
	@JoinColumn(name = "user_fk")
	private User user;
}
