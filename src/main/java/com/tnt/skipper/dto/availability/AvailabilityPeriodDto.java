package com.tnt.skipper.dto.availability;

import com.tnt.skipper.dto.base.BaseModelDto;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
public class AvailabilityPeriodDto extends BaseModelDto {

	@NotNull(message = "error.availability.amount.null")
	private Long amount;

    @NotNull(message = "error.availability.dates.null")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Set<LocalDate> dates = new HashSet<>();
}
