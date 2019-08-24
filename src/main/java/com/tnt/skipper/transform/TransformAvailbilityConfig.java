package com.tnt.skipper.transform;

import com.tnt.skipper.dto.availability.AvailabilityConfigDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.availability.AvailabilityConfig;

import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformAvailbilityConfig {

	/**
	 *
	 * @param account
	 * @param dto
	 * @return
	 */
	public static AvailabilityConfig fromDto(BusinessAccount account, AvailabilityConfigDto dto) {
		AvailabilityConfig ent = new AvailabilityConfig();
		ent.setId(dto.getId());
		ent.setMinDays(dto.getMinDays());
		ent.setMaxDays(dto.getMaxDays());
		ent.setRequireApproval(dto.getRequireApproval());
		ent.setAccount(account);
		ent.setAvailabilities(dto.getAvailabilities().stream().map(av -> TransformAvailability.fromDto(ent, av)).collect(Collectors.toList()));
		return ent;
	}

	/**
	 *
	 * @param ent
	 * @return
	 */
	public static AvailabilityConfigDto toDto(AvailabilityConfig ent) {
		if ( ent == null ) return null;
		AvailabilityConfigDto dto = new AvailabilityConfigDto();
		dto.setId(ent.getId());
		dto.setMinDays(ent.getMinDays());
		dto.setMaxDays(ent.getMaxDays());
		dto.setRequireApproval(ent.getRequireApproval());
		dto.setAvailabilities(ent.getAvailabilities().stream().map(TransformAvailability::toDto).collect(Collectors.toList()));
		return dto;
	}
}
