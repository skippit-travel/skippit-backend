package com.skippit.common;

import jakarta.validation.constraints.NotNull;

public record EntityRef(@NotNull(message = "null") Long id) {
}
