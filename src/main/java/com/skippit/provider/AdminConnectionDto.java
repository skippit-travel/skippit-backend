package com.skippit.provider;

import com.skippit.common.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdminConnectionDto(
        @NotNull ProviderType provider,
        @NotBlank String name,
        @NotBlank String account,
        Long owner,
        boolean canImport,
        boolean canSync,
        boolean canBook,
        @NotNull Status status
) {
}
