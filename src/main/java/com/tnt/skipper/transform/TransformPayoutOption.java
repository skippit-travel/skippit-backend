package com.tnt.skipper.transform;

import com.tnt.skipper.dto.payments.PayoutOptionDto;
import com.tnt.skipper.model.payments.PayoutOption;
import com.tnt.skipper.model.user.User;
import org.springframework.util.StringUtils;

/**
 *
 * @author Tnt
 *
 */
public class TransformPayoutOption {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformPayoutOption() {}

	/**
	 * Transform PayoutOption to PayoutOptionDto
	 *
	 * @param entity The entity to be transformed
	 * @return The transformed dto
	 */
	public static PayoutOptionDto toDto(PayoutOption entity) {
		return PayoutOptionDto.builder()
				.id(entity.getId())
				.type(entity.getType())
				.holderName(entity.getHolderName())
				.bankName(entity.getBankName())
				.swift(entity.getSwift())
				.iban(entity.getIban())
				.build();
	}

	/**
	 * Transform PayoutOptionDto to PayoutOption
	 *
	 * @param dto The dto to be transformed
	 * @return The transformed entity
	 */
	public static PayoutOption fromDto(PayoutOptionDto dto, User user) {
		return PayoutOption.builder()
				.type(dto.getType())
				.holderName(StringUtils.trimWhitespace(dto.getHolderName()))
				.bankName(StringUtils.trimWhitespace(dto.getBankName()))
				.swift(StringUtils.trimWhitespace(dto.getSwift()))
				.iban(StringUtils.trimWhitespace(dto.getIban()))
				.user(user)
				.build();
	}
}
