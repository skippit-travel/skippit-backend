package com.tnt.skipper.model.account.assoc;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.licence.Licence;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@RequiredArgsConstructor
@ToString(exclude = {"account", "licence"})
@Entity
@Table(name = "skp_account_licence_assoc", indexes = {
		@Index(columnList = "account_fk,licence_fk", name = "account_licence_assoc_idx"),
		@Index(columnList = "account_fk", name = "account_licence_assoc_account_fk_idx"),
		@Index(columnList = "licence_fk", name = "account_licence_assoc_licence_fk_idx")
})
public class AccountLicenceAssoc {

	@EmbeddedId
	private ID id;

	@NonNull
	@ManyToOne
	@MapsId("accountFk")
	@JoinColumn(name = "account_fk")
	private Account account;

	@NonNull
	@ManyToOne
	@MapsId("licenceFk")
	@JoinColumn(name = "licence_fk")
	private Licence licence;

	@Data
	@Embeddable
	public static class ID implements Serializable {

		@Column(name = "account_fk")
		private Long accountFk;

		@Column(name = "licence_fk")
		private Long licenceFk;
	}
}
