package com.skippit.listing;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SkipperRejectDto(@NotBlank(message = "null") @Size(max = 1000, message = "max") String reason) {
}
