package com.skippit.yacht;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdminYachtReferenceDto(@NotNull Long connection, @NotNull String scope, @NotBlank String key) {
}
