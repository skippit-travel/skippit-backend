package com.tnt.skipper.model.account.business.assoc;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.account.business.BusinessAccountType;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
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
public class BusinessAccountTypeAssoc extends BaseModel {

	@ManyToOne
	@JoinColumn(name = "account_fk")
	private BusinessAccount account;

	@Enumerated(EnumType.STRING)
	@Column(name = "type")
	private BusinessAccountType type;

	/**
	 * Constructor
	 *
	 */
	public BusinessAccountTypeAssoc() {}

	/**
	 * Constructor
	 *
	 * @param account
	 * @param type
	 */
	public BusinessAccountTypeAssoc(BusinessAccount account, BusinessAccountType type) {
		this.account = account;
		this.type = type;
	}

	public BusinessAccount getAccount() {
		return account;
	}

	public void setAccount(BusinessAccount account) {
		this.account = account;
	}

	public BusinessAccountType getType() {
		return type;
	}

	public void setType(BusinessAccountType type) {
		this.type = type;
	}
}
