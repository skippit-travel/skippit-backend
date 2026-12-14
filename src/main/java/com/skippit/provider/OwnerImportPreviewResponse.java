package com.skippit.provider;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record OwnerImportPreviewResponse(
        @NotNull Long grant,
        @NotNull ProviderType provider,
        @NotNull Boolean once,
        @NotNull Boolean sync,
        @NotNull Boolean presentation,
        @NotNull Boolean calendar,
        @NotNull Boolean booking,
        @NotNull List<PreviewBoat> boats
) {
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record PreviewBoat(
            @NotNull String scope,
            @NotNull String key,
            String name,
            String model,
            String operator,
            String mainPhoto,
            @NotNull Integer departures,
            @NotNull PreviewOutcome outcome,
            Long listing,
            String listingName,
            String detail
    ) {}
}
