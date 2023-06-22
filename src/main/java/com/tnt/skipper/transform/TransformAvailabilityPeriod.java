package com.tnt.skipper.transform;

import com.tnt.skipper.dto.availability.AvailabilityPeriodDto;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.availability.AvailabilityPeriod;
import com.tnt.skipper.model.base.Status;

import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
public class TransformAvailabilityPeriod {

	/**
	 * Private constructor to hide the public implicit one
	 */
	private TransformAvailabilityPeriod() {}

	/**
	 * Transform AvailabilityDto to Availability
	 *
	 * @param availability Availability
	 * @param dto The dto to be transformed
	 * @return The transformed entity
	 */
	public static AvailabilityPeriod fromDto(Availability availability, AvailabilityPeriodDto dto) {

        List<AvailabilityDate> dates = availability.getAvailabilityPeriods()
                .stream()
                .flatMap(period -> period.getAvailabilityDates().stream())
                .toList();

		AvailabilityPeriod availabilityPeriod = new AvailabilityPeriod();
		availabilityPeriod.setId(dto.getId());
		availabilityPeriod.setStatus(Status.AVAILABLE);
		availabilityPeriod.setAmount(dto.getAmount());
		availabilityPeriod.setAvailability(availability);
        availabilityPeriod.setDates(
            dto.getDates().stream()
                .map(date -> {
                    AvailabilityDate newDate = TransformAvailabilityDate.fromDto(availabilityPeriod, date);
                    Long id = dates.stream()
                            .filter(d -> d.getDate().equals(date))
                            .findFirst()
                            .map(AvailabilityDate::getId)
                            .orElse(null);
                    newDate.setId(id);
                    return newDate;
                })
                .collect(Collectors.toSet())
        );
		return availabilityPeriod;
	}

	/**
	 * Transform Availability to AvailabilityDto
	 *
	 * @param ent The entity to be transformed
	 * @return The transformed DTO
	 */
	public static AvailabilityPeriodDto toDto(AvailabilityPeriod ent) {
        return AvailabilityPeriodDto.builder()
                .id(ent.getId())
                .amount(ent.getAmount())
                .dates(ent.getDates())
                .build();
	}
}
