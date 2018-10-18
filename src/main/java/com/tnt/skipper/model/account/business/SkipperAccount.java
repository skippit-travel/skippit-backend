package com.tnt.skipper.model.account.business;

import com.tnt.skipper.dto.account.business.SkipperAccountDto;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

/**
 *
 * @author TnT
 *
 */
@Entity
@DiscriminatorValue("SKIPPER")
public class SkipperAccount extends BusinessAccount {

    /**
     * Constructor
     *
     */
    public SkipperAccount() {}

    /**
     * Constructor
     *
     * @param dto
     */
    public SkipperAccount(SkipperAccountDto dto) {
        this.bio = dto.getBio();
        this.phone = dto.getPhone();
    }
}
