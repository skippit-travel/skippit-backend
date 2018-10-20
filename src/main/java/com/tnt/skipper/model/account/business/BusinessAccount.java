package com.tnt.skipper.model.account.business;

import com.tnt.skipper.model.BaseModel;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@Table(name = "skpr_business_account", indexes = {
    @Index(columnList = "id", name = "skpr_business_account_id_idx")
})
@GenericGenerator(
    name = "SEQ_STORE",
    strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
    parameters = {
            @Parameter(name = "sequence_name", value = "skpr_business_account_id_seq"),
            @Parameter(name = "initial_value", value = "1"),
            @Parameter(name = "increment_size", value = "1")
    }
)
public class BusinessAccount extends BaseModel {

    @Column(name = "bio", columnDefinition="TEXT")
    protected String bio;

    @Column(name = "phone")
    protected String phone;

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}


