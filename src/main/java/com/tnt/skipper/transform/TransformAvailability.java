package com.tnt.skipper.transform;

import com.tnt.skipper.dto.availability.AvailabilityDto;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityConfig;
import com.tnt.skipper.model.base.Status;

import java.time.LocalDate;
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

	/**
	 * Transform AvailabilityDto to Availability
	 *
	 * @param config AvailabilityConfig
	 * @param dto The dto to be transformed
	 * @return The transformed entity
	 */
	public static Availability fromDto(AvailabilityConfig config, AvailabilityDto dto) {
		Availability ent = new Availability();
		ent.setId(dto.getId());
		ent.setStatus(Status.AVAILABLE);
		ent.setEurocents(dto.getEurocents());
		ent.setAvailabilityConfig(config);
		ent.setItems(dto.getItems().stream().map(item -> TransformAvailabilityItem.fromDto(ent, item)).collect(Collectors.toList()));
		return ent;
	}

	/**
	 * Transform Availability to AvailabilityDto
	 *
	 * @param ent The entity to be transformed
	 * @return The transformed DTO
	 */
	public static AvailabilityDto toDto(Availability ent) {
		AvailabilityDto dto = new AvailabilityDto(
				ent.getEurocents(),
				ent.getItems()
						.stream()
						// Do not return items with a date in the past
						.filter(item -> !item.getDate().isBefore(LocalDate.now()))
						.map(TransformAvailabilityItem::toDto)
						.collect(Collectors.toList())
		);
		dto.setId(ent.getId());
		return dto;
	}
}
