package com.tnt.skipper.dto.availability;

import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 *
 * @author TnT
 *
 */
@Data
public class AvailabilityItemDto extends BaseModelDto {

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
	@NotNull(message = "error.availability.item.date.null")
	private LocalDate date;
}
