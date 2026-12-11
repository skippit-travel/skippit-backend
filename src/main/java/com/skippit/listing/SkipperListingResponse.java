package com.skippit.listing;

import jakarta.validation.constraints.NotNull;
import tools.jackson.databind.node.ObjectNode;

public record SkipperListingResponse(@NotNull SkipperListingDto values, @NotNull ObjectNode errors) {
}
