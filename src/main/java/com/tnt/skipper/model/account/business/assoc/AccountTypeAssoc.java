package com.tnt.skipper.model.account.business.assoc;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.account.business.Account;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "skpr_business_account_type_assoc", indexes = {
		@Index(columnList = "id", name = "skpr_business_account_type_assoc_id_idx"),
		@Index(columnList = "account_fk", name = "skpr_business_account_type_assoc_account_fk_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "skpr_business_account_type_assoc_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class AccountTypeAssoc extends BaseModel {

	@ManyToOne
	@JoinColumn(name = "account_fk")
	private Account account;

	@Enumerated(EnumType.STRING)
	@Column(name = "type")
	private BusinessAccountType type;
}
