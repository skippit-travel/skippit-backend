package com.skippit.provider;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GrantReasonDto(@NotBlank @Size(max = 2000) String reason) {
}
