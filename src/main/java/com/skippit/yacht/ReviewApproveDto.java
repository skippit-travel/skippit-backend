package com.skippit.yacht;

import jakarta.validation.constraints.NotNull;

public record ReviewApproveDto(@NotNull Integer revision) {
}
