package com.skippit.yacht;

import com.skippit.common.Status;
import jakarta.validation.constraints.NotNull;

public record OwnerStatusDto(@NotNull Status status) {
}
