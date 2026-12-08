package com.skippit.dto.product.skipper;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SkipperBioEditDto(@NotBlank(message = "null") @Size(max = 1500, message = "max") String bio) {
}
