package com.tnt.skipper.dto.availability;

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
public class AvailabilitiesDto implements Serializable {
	private static final long serialVersionUID = 1L;

	@Valid
	private List<AvailabilityDto> availabilities;
}
