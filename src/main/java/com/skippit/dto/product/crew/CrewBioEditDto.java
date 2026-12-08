package com.skippit.dto.product.crew;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CrewBioEditDto(@NotBlank(message = "null") @Size(max = 1500, message = "max") String bio) {
}
