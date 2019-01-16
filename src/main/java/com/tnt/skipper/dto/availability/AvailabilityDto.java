package com.tnt.skipper.dto.availability;

import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityDto extends BaseModelDto {
//	@NotNull(message = "error.availability.from.null")
	private LocalDate from;
//	@NotNull(message = "error.availability.to.null")
	private LocalDate to;
	@NotNull(message = "error.availability.price.null")
	private Double price;
	@NotNull(message = "error.availability.items.null")
	private List<AvailabilityItemDto> items;
}
