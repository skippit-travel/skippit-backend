package com.tnt.skipper.dto.account.business;

import com.tnt.skipper.model.account.business.BusinessAccountType;

import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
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

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getDescr() {
		return descr;
	}

	public void setDescr(String descr) {
		this.descr = descr;
	}
}
