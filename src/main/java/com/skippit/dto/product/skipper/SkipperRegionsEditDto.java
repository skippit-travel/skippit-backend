package com.skippit.dto.product.skipper;

import com.skippit.dto.location.RegionDto;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SkipperRegionsEditDto(@NotEmpty(message = "null") List<RegionDto> regions) {
}
