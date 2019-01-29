package com.tnt.skipper.dto.availability;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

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

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
	@NotNull(message = "error.availability.item.date.null")
	private LocalDate date;
}
