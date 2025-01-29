package com.skippit.dto.commons;

import com.skippit.dto.area.AreaGroupDto;
import com.skippit.dto.location.CountryDto;
import com.skippit.dto.general.TagDto;
import com.skippit.dto.language.LanguageDto;
import com.skippit.dto.location.LocationDto;
import com.skippit.dto.location.RegionDto;
import com.skippit.dto.qualification.QualificationDto;
import com.skippit.model.product.crew.CrewType;
import lombok.Data;

import java.util.List;

/**
 * @author TnT
 */
@Data
public class CommonsDto {
	private List<CrewType> crewTypes;
	private List<QualificationDto> qualifications;
    private List<CountryDto> countries;
    private List<RegionDto> regions;
    private List<LocationDto> locations;
	private List<LanguageDto> languages;
	private List<AreaGroupDto> areaGroups;
	private List<TagDto> tags;
}