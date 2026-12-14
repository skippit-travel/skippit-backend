package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.provider.ImportMode;

import java.io.Serializable;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ReviewProposal(
        String name,
        Long category,
        String builder,
        String model,
        ImportMode mode,
        Boolean presentation,
        Boolean calendar
) implements Serializable {
    public static ReviewProposal identity(String name, Long category, String builder, String model) {
        return new ReviewProposal(name, category, builder, model, null, null, null);
    }

    public static ReviewProposal claim(String suppliedName, String suppliedModel, ImportMode mode, boolean presentation, boolean calendar) {
        return new ReviewProposal(suppliedName, null, null, suppliedModel, mode, presentation, calendar);
    }
}
