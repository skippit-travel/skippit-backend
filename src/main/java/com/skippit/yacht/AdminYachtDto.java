package com.skippit.yacht;

import com.skippit.common.Status;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record AdminYachtDto(
        @NotNull Status status,
        @NotNull ListingManager manager,
        Long owner,
        @NotNull CharterType charterType,
        @Min(1) Integer maxPersons,
        Long specsSource,
        Long presentationSource,
        Long bookingSource,
        List<@NotBlank String> photos
) {
}
