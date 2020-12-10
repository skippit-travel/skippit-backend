package com.tnt.skipper.model.review;

import com.tnt.skipper.model.account.Account;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
@Entity
@NoArgsConstructor
@RequiredArgsConstructor
@Table(name = "skp_account_review_assoc", indexes = {
		@Index(columnList = "account_fk,review_fk", name = "account_review_assoc_id_idx"),
		@Index(columnList = "account_fk", name = "account_review_assoc_account_fk_idx"),
		@Index(columnList = "review_fk", name = "account_review_assoc_review_fk_idx")
})
public class AccountReviewAssoc {

	@EmbeddedId
	private ID id;

	@NonNull
	@ManyToOne
	@MapsId("accountFk")
	@JoinColumn(name = "account_fk")
	private Account account;

	@NonNull
	@ManyToOne
	@MapsId("reviewFk")
	@JoinColumn(name = "review_fk")
	private Review review;

	@Data
	@Embeddable
	public static class ID implements Serializable {

		@Column(name = "account_fk")
		private Long accountFk;

		@Column(name = "review_fk")
		private Long reviewFk;
	}
}
