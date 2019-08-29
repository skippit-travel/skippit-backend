package com.tnt.skipper.model.account.business.assoc;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.user.User;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"user", "account"})
@Entity
@Table(name = "skpr_user_business_account_assoc", indexes = {
        @Index(columnList = "id", name = "skpr_user_business_account_assoc_id_idx"),
        @Index(columnList = "user_fk", name = "skpr_user_business_account_assoc_user_fk_idx"),
        @Index(columnList = "account_fk", name = "skpr_user_business_account_assoc_account_fk_idx")
})
@GenericGenerator(
        name = "SEQ_STORE",
        strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
        parameters = {
                @Parameter(name = "sequence_name", value = "skpr_user_business_account_assoc_id_seq"),
                @Parameter(name = "initial_value", value = "1"),
                @Parameter(name = "increment_size", value = "1")
        }
)
public class UserBusinessAccountAssoc extends BaseModel {

    @ManyToOne
    @JoinColumn(name = "user_fk")
    private User user;

    @ManyToOne
    @JoinColumn(name = "account_fk")
    private BusinessAccount account;

    /**
     * Default Constructor
     *
     */
    public UserBusinessAccountAssoc() {}

    /**
     * Constructor
     *
     * @param user
     * @param account
     */
    public UserBusinessAccountAssoc(User user, BusinessAccount account) {
        this.user = user;
        this.account = account;
    }
}
