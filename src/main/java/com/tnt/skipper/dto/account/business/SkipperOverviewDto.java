package com.tnt.skipper.dto.account.business;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.dto.file.FileDto;
import lombok.Builder;
import lombok.Data;

/**
 * @author TnT
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class SkipperOverviewDto {
	private Long id;
	private String name;
	private FileDto userPhoto;
	private Boolean requireApproval;
	private OfferDto offer;
}
