package com.tnt.skipper.model.account.business;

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
}
