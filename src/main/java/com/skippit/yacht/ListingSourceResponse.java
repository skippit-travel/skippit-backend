package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.provider.ProviderConnection;
import com.skippit.provider.ProviderType;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ListingSourceResponse(@NotNull SourceGroup group, @NotNull Boolean editable, ProviderType provider, String connection) {
    public static ListingSourceResponse of(SourceGroup group, ProviderConnection source) {
        return source == null
                ? new ListingSourceResponse(group, true, null, null)
                : new ListingSourceResponse(group, false, source.getProvider(), source.getName());
    }
}
