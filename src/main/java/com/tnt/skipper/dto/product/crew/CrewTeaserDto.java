package com.tnt.skipper.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.model.product.crew.CrewType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

/**
 * @author TnT
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class CrewTeaserDto extends BaseModelDto {
	private String name;
	private List<CrewType> types;
	private FileDto userPhoto;
    private Integer completedTrips;
	private OfferDto offer;
}
