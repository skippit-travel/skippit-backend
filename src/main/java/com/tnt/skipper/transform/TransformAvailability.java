package com.tnt.skipper.transform;

import com.tnt.skipper.dto.availability.AvailabilityDto;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.product.crew.Crew;
import org.thymeleaf.util.StringUtils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.TimeZone;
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

    public static Availability get(Crew crew) {
        return Availability.builder()
                .status(Status.AVAILABLE)
                .crew(crew)
                .requireApproval(true)
                .dates(new HashSet<>())
                .build();
    }

	/**
	 * Transform AvailabilityDto to Availability
	 *
	 * @param crew Crew listing
	 * @param dto AvailabilityDto
	 * @return The transformed entity
	 */
	public static Availability fromDto(Crew crew, AvailabilityDto dto) {
		Availability ent = new Availability();
		ent.setId(dto.getId());
		ent.setStatus(Status.AVAILABLE);
		ent.setMinDays(dto.getMinDays());
		ent.setMaxDays(dto.getMaxDays());
		ent.setRequireApproval(dto.getRequireApproval());
		ent.setCrew(crew);
        ent.setDates(
            dto.getDates()
                .stream()
                .map(date -> TransformAvailabilityDate.fromDto(ent, date))
                .collect(Collectors.toSet())
        );
		return ent;
	}

	/**
	 * Transform Availability to AvailabilityDto
	 *
	 * @param ent The entity to be transformed
	 * @return The transformed DTO
	 */
	public static AvailabilityDto toDto(Availability ent, boolean includeDates, String timezone) {
		if ( ent == null ) return null;
		AvailabilityDto dto = new AvailabilityDto();
		dto.setId(ent.getId());
		dto.setMinDays(ent.getMinDays());
		dto.setMaxDays(ent.getMaxDays());
		dto.setRequireApproval(ent.getRequireApproval());
        if (includeDates) {
            LocalDate now = LocalDate.now(
                StringUtils.isEmpty(timezone)
                    ? TimeZone.getDefault().toZoneId()
                    : ZoneId.of(timezone)
            );
            dto.setDates(
                ent.getDates()
                    .stream()
                    .filter(date -> !date.getDate().isBefore(now))
                    .map(TransformAvailabilityDate::toDto)
                    .toList()
            );
        }
		return dto;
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
        availability.setDates(
                dto.getDates()
                        .stream()
                        .map(TransformAvailabilityDate::fromDto)
                        .collect(Collectors.toSet())
        );
    }

    public static void copyOptionsFromDto(Availability availability, AvailabilityDto dto) {
        availability.setMinDays(dto.getMinDays());
        availability.setMaxDays(dto.getMaxDays());
        availability.setRequireApproval(dto.getRequireApproval());
    }
}
