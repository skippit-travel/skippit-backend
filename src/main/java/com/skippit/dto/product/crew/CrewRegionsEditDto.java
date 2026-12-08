package com.skippit.dto.product.crew;

import com.skippit.dto.location.RegionDto;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CrewRegionsEditDto(@NotEmpty(message = "null") List<RegionDto> regions) {
}
