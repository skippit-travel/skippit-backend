package com.tnt.skipper.model.review;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.account.business.BusinessAccount;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Entity
@Table(name = "skpr_review_assoc", indexes = {
		@Index(columnList = "id", name = "skpr_review_assoc_id_idx"),
		@Index(columnList = "account_fk", name = "skpr_review_assoc_account_fk_idx"),
		@Index(columnList = "review_fk", name = "skpr_review_assoc_review_fk_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "skpr_review_assoc_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class ReviewAssoc extends BaseModel {

	@ManyToOne
	@JoinColumn(name = "account_fk")
	private BusinessAccount account;

	@ManyToOne
	@JoinColumn(name = "review_fk")
	private Review review;

	public BusinessAccount getAccount() {
		return account;
	}

	public void setAccount(BusinessAccount account) {
		this.account = account;
	}

	public Review getReview() {
		return review;
	}

	public void setReview(Review review) {
		this.review = review;
	}
}
