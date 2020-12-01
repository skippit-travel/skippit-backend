package com.tnt.skipper.transform;

import com.tnt.skipper.dto.account.business.LegalDto;
import com.tnt.skipper.model.account.business.Legal;

/**
 *
 * @author TnT
 *
 */
public class TransformLegal {

	/**
	 * Private constructor to hide the implicit public one
	 */
	private TransformLegal() {}

	/**
	 * Transform Legal to LegalDto
	 *
	 * @param ent The Legal entity
	 * @return The transformed dto
	 */
	public static LegalDto toDto(Legal ent) {
		if ( ent == null ) return null;
		LegalDto dto = new LegalDto();
		dto.setCompanyName(ent.getCompanyName());
		dto.setActivity(ent.getActivity());
		dto.setTaxpayerId(ent.getTaxpayerId());
		dto.setTaxAuthority(ent.getTaxAuthority());
		dto.setAddress(ent.getAddress());
		dto.setPhone(ent.getPhone());
		dto.setIban(ent.getIban());
		return dto;
	}

	/**
	 * Transform LegalDto to Legal
	 *
	 * @param dto The LegalDto dto
	 * @return The transformed entity
	 */
	public static Legal fromDto(LegalDto dto) {
		if ( dto == null ) return null;
		Legal ent = new Legal();
		ent.setCompanyName(dto.getCompanyName());
		ent.setActivity(dto.getActivity());
		ent.setTaxpayerId(dto.getTaxpayerId());
		ent.setTaxAuthority(dto.getTaxAuthority());
		ent.setAddress(dto.getAddress());
		ent.setPhone(dto.getPhone());
		ent.setIban(dto.getIban());
		return ent;
	}
}
