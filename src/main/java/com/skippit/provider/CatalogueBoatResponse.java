package com.skippit.provider;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record CatalogueBoatResponse(@NotNull String scope, @NotNull String key, String name, String model, String operator, Long listing) {
}
