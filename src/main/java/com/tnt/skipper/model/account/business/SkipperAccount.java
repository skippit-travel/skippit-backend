package com.tnt.skipper.model.account.business;

import com.tnt.skipper.dto.account.business.SkipperAccountDto;
import com.tnt.skipper.model.licence.Licence;

import javax.persistence.*;
import java.util.Set;

/**
 *
 * @author TnT
 *
 */
@Entity
@DiscriminatorValue("SKIPPER")
public class SkipperAccount extends BusinessAccount {

    @ManyToMany(cascade = CascadeType.DETACH)
    @JoinTable(
            name = "skpr_business_account_licence_assoc",
            joinColumns = @JoinColumn(name = "account_fk", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "licence_fk", referencedColumnName = "id"))
    private Set<Licence> licences;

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

	public Set<Licence> getLicences() {
		return licences;
	}

	public void setLicences(Set<Licence> licences) {
		this.licences = licences;
	}
}
