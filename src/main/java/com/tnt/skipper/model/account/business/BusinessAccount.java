package com.tnt.skipper.model.account.business;

import com.tnt.skipper.model.BaseModel;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@Table(name = "skpr_business_account",
        indexes = {
                @Index(columnList = "id", name = "skpr_business_account_id_idx")
        })
@SequenceGenerator(name = "SEQ_STORE", sequenceName = "skpr_business_account_id_seq", allocationSize = 1)
public class BusinessAccount extends BaseModel {

    @Column(name = "phone")
    private String phone;

    @Column(name = "bio", columnDefinition="TEXT")
    private String bio;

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


