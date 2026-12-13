package com.skippit.yacht;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OwnerIdentityDto(
        @NotBlank @Size(max = 120) String name,
        @NotNull Long category,
        @NotBlank @Size(max = 120) String builder,
        @NotBlank @Size(max = 120) String model
) {
}
