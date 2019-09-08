package com.tnt.skipper.model.order;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.user.User;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.time.LocalDate;

/**
 *
 * @author TnT
 *
 */
@Data
@Entity
@Table(name = "skpr_order",
		indexes = {
				@Index(columnList = "id", name = "skpr_order_id_idx"),
				@Index(columnList = "user_fk", name = "skpr_order_user_fk_idx"),
				@Index(columnList = "account_fk", name = "skpr_order_account_fk_idx")
		})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@org.hibernate.annotations.Parameter(name = "sequence_name", value = "skpr_order_id_seq"),
				@org.hibernate.annotations.Parameter(name = "initial_value", value = "1"),
				@org.hibernate.annotations.Parameter(name = "increment_size", value = "1")
		}
)
public class Order extends BaseModel {

	@Enumerated(EnumType.STRING)
	@Column(name = "book_status")
	private BookStatus bookStatus;

	@Column(name = "date_from")
	private LocalDate from;

	@Column(name = "date_to")
	private LocalDate to;

	@Column(name = "eurocents")
	private Long eurocents;

	@ManyToOne
	@JoinColumn(name = "user_fk")
	private User user;

	@ManyToOne
	@JoinColumn(name = "account_fk")
	private BusinessAccount account;

	@Column(name = "braintree_id")
	private String braintreeId;
}
