package com.tnt.skipper.transform;

import com.tnt.skipper.dto.availability.AvailabilityDto;
import com.tnt.skipper.model.account.business.BusinessAccount;
import com.tnt.skipper.model.availability.Availability;

import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformAvailability {

	/**
	 * Transform AvailabilityDto to Availability
	 *
	 * @param account
	 * @param dto
	 * @return
	 */
	public static Availability fromDto(BusinessAccount account, AvailabilityDto dto) {
		Availability ent = new Availability();
		ent.setId(dto.getId());
		ent.setFrom(dto.getFrom());
		ent.setTo(dto.getTo());
		ent.setPrice(dto.getPrice());
		ent.setAccount(account);
		ent.setItems(dto.getItems().stream().map(item -> TransformAvailabilityItem.fromDto(ent, item)).collect(Collectors.toList()));
		return ent;
	}

	/**
	 * Transform Availability to AvailabilityDto
	 *
	 * @param ent
	 * @return
	 */
	public static AvailabilityDto toDto(Availability ent) {
		AvailabilityDto dto = new AvailabilityDto(
				ent.getFrom(),
				ent.getTo(),
				ent.getPrice(),
				ent.getItems().stream().map(TransformAvailabilityItem::toDto).collect(Collectors.toList())
		);
		dto.setId(ent.getId());
		return dto;
	}
}
