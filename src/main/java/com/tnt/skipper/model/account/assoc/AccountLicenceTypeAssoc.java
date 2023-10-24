package com.tnt.skipper.model.account.assoc;

import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.qualification.LicenceType;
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
@Table(name = "skp_account_licence_type_assoc", indexes = {
		@Index(columnList = "account_fk", name = "account_licence_type_assoc_account_fk_idx")
})
public class AccountLicenceTypeAssoc {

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
	private LicenceType type;

	@Data
	@Embeddable
	public static class ID implements Serializable {
		@Column(name = "account_fk")
		private Long accountFk;
	}
}
