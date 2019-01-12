package com.tnt.skipper.model.account.business.assoc;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.licence.Licence;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Entity
@Table(name = "skpr_business_account_licence_assoc", indexes = {
		@Index(columnList = "id", name = "skpr_business_account_licence_assoc_id_idx"),
		@Index(columnList = "account_fk", name = "skpr_business_account_licence_assoc_account_fk_idx"),
		@Index(columnList = "licence_fk", name = "skpr_business_account_licence_assoc_licence_fk_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "skpr_business_account_licence_assoc_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class BusinessAccountLicenceAssoc extends BaseModel {

	@ManyToOne
	@JoinColumn(name = "account_fk")
	private BusinessAccount account;

	@ManyToOne
	@JoinColumn(name = "licence_fk")
	private Licence licence;

	/**
	 * Constructor
	 *
	 */
	public BusinessAccountLicenceAssoc() {}

	/**
	 * Constructor
	 *
	 * @param account
	 * @param licence
	 */
	public BusinessAccountLicenceAssoc(BusinessAccount account, Licence licence) {
		this.account = account;
		this.licence = licence;
	}

	public BusinessAccount getAccount() {
		return account;
	}

	public void setAccount(BusinessAccount account) {
		this.account = account;
	}

	public Licence getLicence() {
		return licence;
	}

	public void setLicence(Licence licence) {
		this.licence = licence;
	}
}
