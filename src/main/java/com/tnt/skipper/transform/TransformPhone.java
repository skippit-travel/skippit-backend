package com.tnt.skipper.transform;

import com.tnt.skipper.dto.account.business.PhoneDto;
import com.tnt.skipper.model.account.Phone;
import org.springframework.util.StringUtils;

/**
 *
 * @author TnT
 *
 */
public class TransformPhone {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformPhone() {}

	/**
	 * Transform PhoneDto to Phone
	 *
	 * @param dto PhoneDto to be transformed
	 * @return The transformed Phone
	 */
	public static Phone fromDto(PhoneDto dto) {
		if ( dto == null ) return null;
		return Phone.builder()
				.dialCode(StringUtils.trimAllWhitespace(dto.getDialCode()))
				.rawValue(StringUtils.trimAllWhitespace(dto.getRawValue()))
				.value(StringUtils.trimAllWhitespace(dto.getValue()))
				.build();
	}

	/**
	 * Transform Phone to PhoneDto
	 *
	 * @param ent Phone to be transformed
	 * @return The transformed PhoneDto
	 */
	public static PhoneDto toDto(Phone ent) {
		if ( ent == null ) return null;
		return PhoneDto.builder()
				.dialCode(ent.getDialCode())
				.rawValue(ent.getRawValue())
				.value(ent.getValue())
				.build();
	}

	/**
	 * Transform PhoneDto to Phone
	 * If dto properties are null copy from entity to not lose them.
	 *
	 * @param dto Dto from which to copy
	 * @param ent Entity to which to copy
	 */
	public static Phone update(PhoneDto dto, Phone ent) {
		Phone.PhoneBuilder builder = ent != null ? ent.toBuilder() : Phone.builder();
		if ( dto != null ) {
			if ( !StringUtils.isEmpty(dto.getDialCode()) ) {
				builder = builder.dialCode(StringUtils.trimAllWhitespace(dto.getDialCode()));
			}
			if ( !StringUtils.isEmpty(dto.getRawValue()) ) {
				builder = builder.rawValue(StringUtils.trimAllWhitespace(dto.getRawValue()));
			}
			if ( !StringUtils.isEmpty(dto.getValue()) ) {
				builder = builder.value(StringUtils.trimAllWhitespace(dto.getValue()));
			}
		}
		return builder.build();
	}
}
