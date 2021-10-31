package com.tnt.skipper.transform;

import com.tnt.skipper.dto.availability.AvailabilityItemDto;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityItem;
import com.tnt.skipper.model.base.Status;

import java.time.LocalDate;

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
	 * Create new AvailabilityItem
	 *
	 * @param day LocalDate
	 * @return New AvailabilityItem
	 */
	public static AvailabilityItem get(LocalDate day, Availability availability) {
		var item = new AvailabilityItem();
		item.setDate(day);
		item.setAvailability(availability);
		return item;
	}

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
		ent.setStatus(Status.AVAILABLE);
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
