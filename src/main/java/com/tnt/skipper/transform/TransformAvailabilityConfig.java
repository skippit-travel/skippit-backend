package com.tnt.skipper.transform;

import com.tnt.skipper.dto.availability.AvailabilityConfigDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.base.Status;

import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformAvailabilityConfig {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformAvailabilityConfig() {}

	/**
	 * Transform AvailabilityConfigDto to AvailabilityConfig
	 *
	 * @param account Profile listing account
	 * @param dto Availability config dto
	 * @return The transformed entity
	 */
	public static AvailabilityConfig fromDto(Account account, AvailabilityConfigDto dto) {
		AvailabilityConfig ent = new AvailabilityConfig();
		ent.setId(dto.getId());
		ent.setStatus(Status.AVAILABLE);
		ent.setMinDays(dto.getMinDays());
		ent.setMaxDays(dto.getMaxDays());
		ent.setRequireApproval(dto.getRequireApproval());
		ent.setAccount(account);
		ent.setAvailabilities(dto.getAvailabilities().stream().map(av -> TransformAvailability.fromDto(ent, av)).collect(Collectors.toList()));
		return ent;
	}

	/**
	 * Transform AvailabilityConfig to AvailabilityConfigDto
	 *
	 * @param ent The entity to be transformed
	 * @return The transformed DTO
	 */
	public static AvailabilityConfigDto toDto(AvailabilityConfig ent) {
		if ( ent == null ) return null;
		AvailabilityConfigDto dto = new AvailabilityConfigDto();
		dto.setId(ent.getId());
		dto.setMinDays(ent.getMinDays());
		dto.setMaxDays(ent.getMaxDays());
		dto.setRequireApproval(ent.getRequireApproval());
		dto.setAvailabilities(
				ent.getAvailabilities()
						.stream()
						.map(TransformAvailability::toDto)
						.collect(Collectors.toList())
		);
		return dto;
	}
}
