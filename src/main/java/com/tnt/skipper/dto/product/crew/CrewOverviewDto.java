package com.tnt.skipper.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.booking.OfferDto;
import lombok.Builder;
import lombok.Data;

/**
 * @author TnT
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class CrewOverviewDto {
    private CrewDto crew;
	private OfferDto offer;
	private Boolean requireApproval;
}
