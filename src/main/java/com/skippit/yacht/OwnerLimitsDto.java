package com.skippit.yacht;

import jakarta.validation.constraints.Min;

public record OwnerLimitsDto(@Min(1) Integer minDays, @Min(1) Integer maxDays) {
}
