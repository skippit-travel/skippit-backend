package com.skippit.user;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record LocaleDto(@NotNull @Pattern(regexp = LocaleDto.SUPPORTED) String locale) {
    public static final String SUPPORTED = "en|el";
}
