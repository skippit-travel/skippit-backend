package com.tnt.skipper.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.tnt.skipper.dto.UserDto;
import com.tnt.skipper.dto.area.AreaGroupDto;
import com.tnt.skipper.dto.base.BaseModelDto;
import com.tnt.skipper.dto.booking.OfferDto;
import com.tnt.skipper.dto.file.FileDto;
import com.tnt.skipper.dto.general.TagDto;
import com.tnt.skipper.model.product.crew.CrewType;
import com.tnt.skipper.model.language.Language;
import com.tnt.skipper.model.qualification.LicenceType;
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
public class CrewDto extends BaseModelDto {
	private String name;
	private String bio;
	private List<CrewType> types;
	private List<Language> languages;
	private List<AreaGroupDto> areaGroups;
	private List<LicenceType> licenceTypes;
	private List<CrewQualificationDto> qualifications;
	private List<TagDto> tags;
	private FileDto cv;
	private List<FileDto> galleryPhotos;
    private Integer completedTrips;
	private Boolean requireApproval;
    private UserDto user;
    private OfferDto offer;
}
