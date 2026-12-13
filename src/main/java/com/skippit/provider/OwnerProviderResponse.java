package com.skippit.provider;

import jakarta.validation.constraints.NotNull;

public record OwnerProviderResponse(@NotNull ProviderType provider) {
}
