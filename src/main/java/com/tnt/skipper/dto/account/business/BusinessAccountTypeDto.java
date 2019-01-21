package com.tnt.skipper.dto.account.business;

import com.tnt.skipper.model.account.business.BusinessAccountType;
import lombok.Data;

import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
public class BusinessAccountTypeDto implements Serializable {
	private static final long serialVersionUID = 1L;

	private String code;
	private String descr;

	/**
	 * Constructor
	 *
	 * @param type
	 */
	public BusinessAccountTypeDto(BusinessAccountType type) {
		this.code = type.getCode();
		this.descr = type.getDescr();
	}
}
