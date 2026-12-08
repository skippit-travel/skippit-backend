package com.skippit.dto.product.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.product.yacht.SailType;

import java.util.Locale;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SailTypeResponse(Long id, String name) {
    public static SailTypeResponse from(SailType sailType) {
        if (sailType == null) return null;
        return new SailTypeResponse(sailType.getId(), sailType.getName().get(Locale.ENGLISH));
    }
}
