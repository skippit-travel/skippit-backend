package com.tnt.skipper.dto.availability;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;

/**
 *
 * @author TnT
 *
 */
@Data
public class AvailabilityItemDto implements Serializable {
	private static final long serialVersionUID = 1L;

	@NotNull(message = "error.availability.item.date.null")
	private LocalDate date;
}
