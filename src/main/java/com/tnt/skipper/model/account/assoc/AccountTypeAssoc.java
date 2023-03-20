package com.tnt.skipper.model.account.assoc;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.account.AccountType;
import lombok.*;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@RequiredArgsConstructor
@ToString(exclude = {"account", "type"})
@Entity
@Table(name = "skp_account_type_assoc", indexes = {
		@Index(columnList = "account_fk", name = "account_type_assoc_idx"),
		@Index(columnList = "account_fk", name = "account_type_assoc_account_fk_idx")
})
public class AccountTypeAssoc {

	@EmbeddedId
	private ID id;

	@NonNull
	@ManyToOne
	@MapsId("accountFk")
	@JoinColumn(name = "account_fk")
	private Account account;

	@NonNull
	@Enumerated(EnumType.STRING)
	@Column(name = "type")
	private AccountType type;

	@Data
	@Embeddable
	public static class ID implements Serializable {
		@Column(name = "account_fk")
		private Long accountFk;
	}
}
