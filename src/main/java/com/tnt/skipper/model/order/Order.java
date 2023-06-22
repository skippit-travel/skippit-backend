package com.tnt.skipper.model.order;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

/**
 *
 * @author TnT
 *
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@Entity
@Table(name = "skp_order",
    indexes = {
        @Index(columnList = "id", name = "order_id_idx"),
        @Index(columnList = "user_fk", name = "order_user_fk_idx"),
        @Index(columnList = "account_fk", name = "order_account_fk_idx")
    })
public class Order extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

	@Enumerated(EnumType.STRING)
	@Column(name = "book_status")
	private BookStatus bookStatus;

	@Column(name = "date_from")
	private LocalDate from;

	@Column(name = "date_to")
	private LocalDate to;

	private Long eurocents;
    private Long commission;
    private Long vat;
    private Long total;

	@ManyToOne
	@JoinColumn(name = "user_fk")
	private User user;

	@ManyToOne
	@JoinColumn(name = "account_fk")
	private Account account;

	@Column(name = "braintree_id")
	private String braintreeId;
}
