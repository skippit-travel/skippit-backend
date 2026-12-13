package com.skippit.provider;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AdminGrantDto(
        @NotNull Long connection,
        @NotEmpty @Size(max = 500) List<@Valid GrantVesselDto> vessels,
        boolean canImport,
        boolean canSync,
        boolean canBook,
        boolean presentation,
        boolean calendar
) {
    public record GrantVesselDto(@NotBlank @Size(max = 100) String scope, @NotBlank @Size(max = 100) String key) {}
}
