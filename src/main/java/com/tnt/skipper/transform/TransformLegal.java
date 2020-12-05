package com.tnt.skipper.transform;

import com.tnt.skipper.dto.account.business.LegalDto;
import com.tnt.skipper.model.account.Legal;
import org.springframework.util.StringUtils;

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
//		dto.setPhone(ent.getPhone());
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
//		ent.setPhone(dto.getPhone());
		ent.setIban(dto.getIban());
		return ent;
	}

	/**
	 * Transform non empty props from LegalDto to Legal
	 *
	 * @param dto Dto to be transformed
	 * @return Transformed entity
	 */
	public static Legal copyFromDto(LegalDto dto, Legal ent) {
		if ( dto == null ) return ent;
		if ( ent == null ) ent = new Legal();
		Legal entNew = new Legal();
		entNew.setCompanyName(!StringUtils.isEmpty(dto.getCompanyName()) ? StringUtils.trimAllWhitespace(dto.getCompanyName()) : ent.getCompanyName());
		entNew.setActivity(!StringUtils.isEmpty(dto.getActivity()) ? StringUtils.trimAllWhitespace(dto.getActivity()) : ent.getActivity());
		entNew.setTaxpayerId(!StringUtils.isEmpty(dto.getTaxpayerId()) ? StringUtils.trimAllWhitespace(dto.getTaxpayerId()) : ent.getTaxpayerId());
		entNew.setTaxAuthority(!StringUtils.isEmpty(dto.getTaxAuthority()) ? StringUtils.trimAllWhitespace(dto.getTaxAuthority()) : ent.getTaxAuthority());
		entNew.setAddress(!StringUtils.isEmpty(dto.getAddress()) ? StringUtils.trimAllWhitespace(dto.getAddress()) : ent.getAddress());
//		entNew.setPhone(!StringUtils.isEmpty(dto.getPhone()) ? StringUtils.trimAllWhitespace(dto.getPhone()) : ent.getPhone());
		entNew.setIban(!StringUtils.isEmpty(dto.getIban()) ? StringUtils.trimAllWhitespace(dto.getIban()) : ent.getIban());
		return entNew;
	}
}
