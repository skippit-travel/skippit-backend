package com.tnt.skipper.dto.availability;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import jakarta.validation.Valid;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class AvailabilityDto extends BaseModelDto {

	private Integer minDays;
	private Integer maxDays;
	private Boolean requireApproval;

    @Valid
    private List<AvailabilityDateDto> dates;

	@Valid
	private List<AvailabilityPeriodDto> availabilityPeriods;
}
