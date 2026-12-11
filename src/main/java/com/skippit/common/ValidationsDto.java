package com.skippit.common;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ValidationsDto(@NotNull List<ErrorDto> errors) {}
