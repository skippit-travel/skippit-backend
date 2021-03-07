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
	 * Private constructor to hide the public implicit one
	 */
	private TransformAvailabilityItem() {}

	/**
	 * Transform AvailabilityItemDto to AvailabilityItem
	 *
	 * @param availability Availability
	 * @param dto DTO to be transformed
	 * @return The transformed entity
	 */
	public static AvailabilityItem fromDto(Availability availability, AvailabilityItemDto dto) {
		AvailabilityItem ent = new AvailabilityItem();
		ent.setId(dto.getId());
		ent.setAvailability(availability);
		ent.setDate(dto.getDate());
		return ent;
	}

	/**
	 * Transform AvailabilityItem to AvailabilityItemDto
	 *
	 * @param ent The entity to be transformed
	 * @return The transformed DTO
	 */
	public static AvailabilityItemDto toDto(AvailabilityItem ent) {
		AvailabilityItemDto dto = new AvailabilityItemDto();
		dto.setId(ent.getId());
		dto.setDate(ent.getDate());
		return dto;
	}
}
