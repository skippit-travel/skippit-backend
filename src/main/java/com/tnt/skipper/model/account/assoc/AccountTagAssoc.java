package com.tnt.skipper.model.account.assoc;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.general.Tag;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 * @author TnT
 */
@Data
@NoArgsConstructor
@RequiredArgsConstructor
@Entity
@Table(name = "skp_account_tag_assoc", indexes = {
		@Index(columnList = "account_fk,tag_fk", name = "account_tag_assoc_id_idx"),
		@Index(columnList = "account_fk", name = "account_tag_assoc_account_fk_idx"),
		@Index(columnList = "tag_fk", name = "account_tag_assoc_tag_fk_idx")
})
public class AccountTagAssoc {

	@EmbeddedId
	private AccountTagAssoc.ID id;

	@NonNull
	@ManyToOne
	@MapsId("accountFk")
	@JoinColumn(name = "account_fk")
	private Account account;

	@NonNull
	@ManyToOne
	@MapsId("tagFk")
	@JoinColumn(name = "tag_fk")
	private Tag tag;

	@Data
	@Embeddable
	public static class ID implements Serializable {

		@Column(name = "account_fk")
		private Long accountFk;

		@Column(name = "tag_fk")
		private Long tagFk;
	}
}
