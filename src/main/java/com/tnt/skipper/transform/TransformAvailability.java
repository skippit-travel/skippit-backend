package com.tnt.skipper.transform;

import com.tnt.skipper.dto.availability.AvailabilityDto;
import com.tnt.skipper.model.account.Account;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.base.Status;

import java.util.HashSet;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformAvailability {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformAvailability() {}

    public static Availability get(Account account) {
        return Availability.builder()
                .status(Status.AVAILABLE)
                .account(account)
                .availabilityPeriods(new HashSet<>())
                .build();
    }

	/**
	 * Transform AvailabilityDto to Availability
	 *
	 * @param account Profile listing account
	 * @param dto AvailabilityDto
	 * @return The transformed entity
	 */
	public static Availability fromDto(Account account, AvailabilityDto dto) {
		Availability ent = new Availability();
		ent.setId(dto.getId());
		ent.setStatus(Status.AVAILABLE);
		ent.setMinDays(dto.getMinDays());
		ent.setMaxDays(dto.getMaxDays());
		ent.setRequireApproval(dto.getRequireApproval());
		ent.setAccount(account);
		ent.setAvailabilityPeriods(
            dto.getAvailabilityPeriods()
                .stream()
                .map(av -> TransformAvailabilityPeriod.fromDto(ent, av))
                .collect(Collectors.toSet())
        );
		return ent;
	}

    /**
     * Copy AvailabilityDto to Availability
     *
     * @param availability Availability
     * @param dto AvailabilityDto
     */
    public static void copyFromDto(Availability availability, AvailabilityDto dto) {
        availability.setMinDays(dto.getMinDays());
        availability.setMaxDays(dto.getMaxDays());
        availability.setRequireApproval(dto.getRequireApproval());
        availability.setAvailabilityPeriods(
            dto.getAvailabilityPeriods()
                .stream()
                .map(av -> TransformAvailabilityPeriod.fromDto(availability, av))
                .collect(Collectors.toSet())
        );
    }

	/**
	 * Transform Availability to AvailabilityDto
	 *
	 * @param ent The entity to be transformed
	 * @return The transformed DTO
	 */
	public static AvailabilityDto toDto(Availability ent) {
		if ( ent == null ) return null;
		AvailabilityDto dto = new AvailabilityDto();
		dto.setId(ent.getId());
		dto.setMinDays(ent.getMinDays());
		dto.setMaxDays(ent.getMaxDays());
		dto.setRequireApproval(ent.getRequireApproval());
		dto.setAvailabilityPeriods(
            ent.getAvailabilityPeriods()
                .stream()
                .map(TransformAvailabilityPeriod::toDto)
                .toList()
		);
		return dto;
	}
}
