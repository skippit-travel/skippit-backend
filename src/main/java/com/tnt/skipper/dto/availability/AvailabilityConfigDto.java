package com.tnt.skipper.dto.availability;

import com.tnt.skipper.dto.base.BaseModelDto;
import lombok.Data;

import javax.validation.Valid;
import java.io.Serializable;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Data
public class AvailabilityConfigDto extends BaseModelDto {
	private static final long serialVersionUID = 1L;

	private Integer minDays;
	private Integer maxDays;
	private Boolean requireApproval;

	@Valid
	private List<AvailabilityDto> availabilities;
}
