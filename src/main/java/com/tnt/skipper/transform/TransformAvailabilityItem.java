package com.tnt.skipper.transform;

import com.tnt.skipper.dto.availability.AvailabilityItemDto;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityItem;

/**
 *
 * @author Tnt
 *
 */
public class TransformAvailabilityItem {

	/**
	 * Transform AvailabilityItemDto to AvailabilityItem
	 *
	 * @param dto
	 * @return
	 */
	public static final AvailabilityItem fromDto(Availability availability, AvailabilityItemDto dto) {
		AvailabilityItem ent = new AvailabilityItem();
		ent.setId(dto.getId());
		ent.setAvailability(availability);
		ent.setDate(dto.getDate());
		return ent;
	}

	/**
	 * Transform AvailabilityItem to AvailabilityItemDto
	 *
	 * @param ent
	 * @return
	 */
	public static final AvailabilityItemDto toDto(AvailabilityItem ent) {
		AvailabilityItemDto dto = new AvailabilityItemDto();
		dto.setId(ent.getId());
		dto.setDate(ent.getDate());
		return dto;
	}
}
