package com.skippit.dto.product.crew;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.dto.UserDto;
import com.skippit.dto.area.AreaGroupDto;
import com.skippit.dto.booking.OfferDto;
import com.skippit.dto.file.FileDto;
import com.skippit.dto.file.IFileDto;
import com.skippit.dto.file.ImageDto;
import com.skippit.dto.general.TagDto;
import com.skippit.dto.location.RegionDto;
import com.skippit.dto.product.ProductDto;
import com.skippit.model.product.crew.CrewType;
import com.skippit.model.language.Language;
import com.skippit.model.qualification.LicenceType;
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
public class CrewDto extends ProductDto {
	private String name;
	private String bio;
	private List<CrewType> types;
	private List<Language> languages;
    private List<RegionDto> regions;
	private List<AreaGroupDto> areaGroups;
	private List<LicenceType> licenceTypes;
	private List<CrewQualificationDto> qualifications;
	private List<TagDto> tags;
	private IFileDto cv;
	private List<ImageDto> galleryPhotos;
    private Integer completedTrips;
	private Boolean requireApproval;
    private OfferDto offer;
}
