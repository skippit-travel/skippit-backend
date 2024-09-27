package com.skippit.transform;

import com.skippit.dto.availability.AvailabilityDto;
import com.skippit.model.availability.Availability;
import com.skippit.model.base.Status;
import com.skippit.model.product.Product;
import com.skippit.model.product.crew.Crew;
import com.skippit.utils.DateUtils;

import java.time.LocalDate;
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

    /**
     * Retrieves an Availability object with default values based on the provided Product.
     *
     * @param product the Product object
     * @return Availability
     */
    public static Availability get(Long id, Product product) {
        return Availability.builder()
                .id(id)
                .status(Status.AVAILABLE)
                .product(product)
                .requireApproval(true)
                .dates(new HashSet<>())
                .build();
    }

    /**
     * Retrieves an Availability object with default values based on the provided Crew.
     *
     * @param crew the Crew object
     * @return Availability
     */
    public static Availability get(Crew crew) {
        return Availability.builder()
                .status(Status.AVAILABLE)
                .product(crew)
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
		ent.setProduct(crew);
        ent.setDates(
            dto.getDates()
                .stream()
                .map(date -> TransformAvailabilityDate.fromDto(ent, date))
                .collect(Collectors.toSet())
        );
		return ent;
	}

    /**
     * Copy options from AvailabilityDto to Availability object.
     *
     * @param availability The Availability object to copy options to
     * @param dto The AvailabilityDto object to copy options from
     */
    public static void copyOptionsFromDto(Availability availability, AvailabilityDto dto) {
        availability.setMinDays(dto.getMinDays());
        availability.setMaxDays(dto.getMaxDays());
        availability.setRequireApproval(dto.getRequireApproval());
    }

	/**
	 * Transform Availability to AvailabilityDto
	 *
	 * @param availability The entity to be transformed
	 * @return The transformed DTO
	 */
	public static AvailabilityDto toDto(Availability availability, boolean includeDates, String timezone) {
        var toBeTransformed = availability != null ? availability : new Availability();

        AvailabilityDto dto = AvailabilityDto.builder()
                .id(toBeTransformed.getId())
                .minDays(toBeTransformed.getMinDays())
                .maxDays(toBeTransformed.getMaxDays())
                .requireApproval(toBeTransformed.getRequireApproval())
                .build();

        if (includeDates) {
            LocalDate now = DateUtils.nowZoned(timezone);
            dto.setDates(
                toBeTransformed.getDates()
                    .stream()
                    .filter(date -> !date.getDate().isBefore(now))
                    .map(TransformAvailabilityDate::toDto)
                    .toList()
            );
        }
		return dto;
	}
}
