package com.skippit.listing;

import com.skippit.common.EntityRef;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SkipperRegionsEditDto(@NotEmpty(message = "null") List<@NotNull(message = "null") @Valid EntityRef> regions) {
}
