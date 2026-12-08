package com.skippit.dto.commons;

import com.skippit.dto.area.AreaGroupResponse;
import com.skippit.dto.location.CountryResponse;
import com.skippit.dto.general.TagResponse;
import com.skippit.dto.language.LanguageResponse;
import com.skippit.dto.location.LocationResponse;
import com.skippit.dto.location.RegionResponse;
import com.skippit.dto.qualification.QualificationResponse;
import com.skippit.model.product.skipper.SkipperType;
import lombok.Data;

import java.util.List;

@Data
public class CommonsDto {
    private List<SkipperType> crewTypes;
    private List<QualificationResponse> qualifications;
    private List<CountryResponse> countries;
    private List<RegionResponse> regions;
    private List<LocationResponse> locations;
    private List<LanguageResponse> languages;
    private List<AreaGroupResponse> areaGroups;
    private List<TagResponse> tags;
}
