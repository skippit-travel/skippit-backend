package com.skippit.reference;

import com.skippit.location.AreaGroupResponse;
import com.skippit.location.CountryResponse;
import com.skippit.location.LocationResponse;
import com.skippit.location.RegionResponse;
import com.skippit.skipper.CrewType;
import lombok.Data;

import java.util.List;

@Data
public class CommonsDto {
    private List<CrewType> crewTypes;
    private List<QualificationResponse> qualifications;
    private List<CountryResponse> countries;
    private List<RegionResponse> regions;
    private List<LocationResponse> locations;
    private List<LanguageResponse> languages;
    private List<AreaGroupResponse> areaGroups;
    private List<TagResponse> tags;
}
