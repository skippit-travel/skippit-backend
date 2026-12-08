package com.skippit.dto.product.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.product.yacht.YachtCategory;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record YachtCategoryResponse(Long id, String name) {
    public static YachtCategoryResponse from(YachtCategory category) {
        return new YachtCategoryResponse(category.getId(), category.getName().get(Locale.ENGLISH));
    }
}
