package com.tnt.skipper.model.account.business.assoc;

import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.area.AreaGroup;
import com.tnt.skipper.model.base.BaseModel;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Data
@Entity
@Table(name = "skpr_business_account_area_group_assoc", indexes = {
        @Index(columnList = "id", name = "skpr_business_account_area_group_assoc_id_idx"),
        @Index(columnList = "account_fk", name = "skpr_business_account_area_group_assoc_account_fk_idx"),
        @Index(columnList = "area_group_fk", name = "skpr_business_account_area_group_assoc_area_group_fk_idx"),
})
@GenericGenerator(
        name = "SEQ_STORE",
        strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
        parameters = {
                @Parameter(name = "sequence_name", value = "skpr_business_account_character_assoc_id_seq"),
                @Parameter(name = "initial_value", value = "1"),
                @Parameter(name = "increment_size", value = "1")
        }
)
public class BusinessAccountAreaGroupAssoc extends BaseModel {

    @ManyToOne
    @JoinColumn(name = "account_fk")
    private BusinessAccount account;

    @ManyToOne
    @JoinColumn(name = "area_group_fk")
    private AreaGroup areaGroup;

    /**
     * Constructor
     *
     */
    public BusinessAccountAreaGroupAssoc() {}

    /**
     * Constructor
     *
     * @param account
     * @param areaGroup
     */
    public BusinessAccountAreaGroupAssoc(BusinessAccount account, AreaGroup areaGroup) {
        this.account = account;
        this.areaGroup = areaGroup;
    }
}
