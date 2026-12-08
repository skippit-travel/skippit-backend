package com.skippit.listing;

import com.skippit.location.RegionDto;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SkipperRegionsEditDto(@NotEmpty(message = "null") List<RegionDto> regions) {
}
