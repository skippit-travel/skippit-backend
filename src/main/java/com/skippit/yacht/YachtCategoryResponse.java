package com.skippit.yacht;

import jakarta.validation.constraints.NotNull;

import java.util.Locale;

public record YachtCategoryResponse(@NotNull Long id, @NotNull String name) {
    public static YachtCategoryResponse from(YachtCategory category, Locale locale) {
        if (category == null) return null;
        return new YachtCategoryResponse(category.getId(), category.getName().get(locale));
    }
}
