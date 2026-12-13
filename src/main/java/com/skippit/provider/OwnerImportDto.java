package com.skippit.provider;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OwnerImportDto(
        @NotNull ImportMode mode,
        boolean presentation,
        boolean calendar,
        @NotEmpty @Size(max = 100) List<@Valid Boat> boats
) {
    public record Boat(@NotBlank String scope, @NotBlank String key, @NotNull PreviewOutcome expected, Long listing) {}
}
