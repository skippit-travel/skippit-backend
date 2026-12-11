package com.skippit.nausys;

import jakarta.validation.constraints.NotNull;

public record AdminNausysLocationDto(@NotNull Long nausysId, @NotNull String name) {
}
