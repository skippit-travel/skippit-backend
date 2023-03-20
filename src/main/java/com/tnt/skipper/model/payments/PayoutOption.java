package com.tnt.skipper.model.payments;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 *
 * @author TnT
 *
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_payout_option", indexes = {
    @Index(columnList = "id", name = "payout_option_id_idx")
})
public class PayoutOption extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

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
