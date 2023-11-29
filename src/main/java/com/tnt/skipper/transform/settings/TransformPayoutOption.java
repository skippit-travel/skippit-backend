package com.tnt.skipper.transform.settings;

import com.tnt.skipper.dto.payments.PayoutOptionDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.settings.PayoutOption;
import com.tnt.skipper.model.user.User;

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
                .status(Status.ACTIVE)
				.holderName(dto.getHolderName().strip())
				.bankName(dto.getBankName().strip())
				.swift(dto.getSwift().strip())
				.iban(dto.getIban().strip())
				.user(user)
				.build();
	}
}
