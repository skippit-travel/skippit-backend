package com.tnt.skipper.transform.settings;

import com.tnt.skipper.dto.settings.CompanyDetailsDto;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.settings.CompanyDetails;
import com.tnt.skipper.model.user.User;

import java.util.Optional;

/**
 *
 * @author Tnt
 *
 */
public class TransformCompanyDetails {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformCompanyDetails() {}

	/**
	 * Transform CompanyDetails to CompanyDetailsDto
	 *
	 * @param entity The entity to be transformed
	 * @return The transformed dto
	 */
	public static CompanyDetailsDto toDto(CompanyDetails entity) {
		return CompanyDetailsDto.builder()
				.id(entity.getId())
                .name(entity.getName())
                .address(entity.getAddress())
                .vat(entity.getVat())
				.build();
	}

	/**
	 * Transform CompanyDetailsDto to CompanyDetails
	 *
	 * @param dto The dto to be transformed
	 * @return The transformed entity
	 */
	public static CompanyDetails fromDto(CompanyDetailsDto dto, User user) {
		return CompanyDetails.builder()
                .id(dto.getId())
                .status(Status.ACTIVE)
                .name(Optional.ofNullable(dto.getName()).map(String::trim).orElse(null))
                .address(Optional.ofNullable(dto.getAddress()).map(String::trim).orElse(null))
                .vat(Optional.ofNullable(dto.getVat()).map(String::trim).orElse(null))
				.user(user)
				.build();
	}
}
