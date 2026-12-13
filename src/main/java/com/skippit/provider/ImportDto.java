package com.skippit.provider;

import com.skippit.yacht.ListingManager;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ImportDto(@NotNull ImportMode mode, @NotNull ListingManager manager, Long owner, List<@Valid LocalYachtDto> yachts) {
}
