package com.skippit.dto.commons;

import com.skippit.dto.area.AreaGroupResponse;
import com.skippit.dto.location.CountryDto;
import com.skippit.dto.general.TagResponse;
import com.skippit.dto.language.LanguageResponse;
import com.skippit.dto.location.LocationDto;
import com.skippit.dto.location.RegionDto;
import com.skippit.dto.qualification.QualificationResponse;
import com.skippit.model.product.crew.CrewType;
import lombok.Data;

import java.util.List;

@Data
public class CommonsDto {
    private List<CrewType> crewTypes;
    private List<QualificationResponse> qualifications;
    private List<CountryDto> countries;
    private List<RegionDto> regions;
    private List<LocationDto> locations;
    private List<LanguageResponse> languages;
    private List<AreaGroupResponse> areaGroups;
    private List<TagResponse> tags;
}
