package com.tnt.skipper.model.account.business.assoc;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.location.WorkingArea;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Entity
@Table(name = "skpr_business_account_working_area_assoc", indexes = {
		@Index(columnList = "id", name = "skpr_business_account_working_area_assoc_id_idx"),
		@Index(columnList = "account_fk", name = "skpr_business_account_working_area_assoc_account_fk_idx"),
		@Index(columnList = "working_area_fk", name = "skpr_business_account_working_area_assoc_working_area_fk_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "skpr_business_account_working_area_assoc_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class BusinessAccountWorkingAreaAssoc extends BaseModel {

    @ManyToOne
    @JoinColumn(name = "account_fk")
	private BusinessAccount account;

    @ManyToOne
    @JoinColumn(name = "working_area_fk")
    private WorkingArea workingArea;

	/**
	 * Constructor
	 *
	 */
	public BusinessAccountWorkingAreaAssoc() {}

	/**
	 * Constructor
	 *
	 * @param account
	 * @param workingArea
	 */
    public BusinessAccountWorkingAreaAssoc(BusinessAccount account, WorkingArea workingArea) {
    	this.account = account;
    	this.workingArea = workingArea;
	}

    public BusinessAccount getAccount() {
        return account;
    }

    public void setAccount(BusinessAccount account) {
        this.account = account;
    }

    public WorkingArea getWorkingArea() {
        return workingArea;
    }

    public void setWorkingArea(WorkingArea workingArea) {
        this.workingArea = workingArea;
    }
}
