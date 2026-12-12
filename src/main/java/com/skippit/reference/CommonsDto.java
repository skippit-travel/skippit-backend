package com.skippit.reference;

import com.skippit.location.CountryResponse;
import com.skippit.skipper.CrewType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CommonsDto {
    @NotNull
    private List<CrewType> crewTypes;
    @NotNull
    private List<QualificationResponse> qualifications;
    @NotNull
    private List<CountryResponse> countries;
    @NotNull
    private List<LanguageResponse> languages;
    @NotNull
    private List<TagResponse> tags;
}
