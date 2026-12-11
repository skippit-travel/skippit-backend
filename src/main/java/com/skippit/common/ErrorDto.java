package com.skippit.common;

import jakarta.validation.constraints.NotNull;

public record ErrorDto(@NotNull String code, String message) {}

