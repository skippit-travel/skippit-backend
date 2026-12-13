package com.skippit.provider;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OwnerGrantRequestDto(@NotNull ProviderType provider, @NotBlank @Size(max = 200) String account, @Size(max = 2000) String note) {
}
