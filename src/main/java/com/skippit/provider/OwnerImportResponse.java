package com.skippit.provider;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record OwnerImportResponse(@NotNull List<Result> results) {
    public enum Outcome {
        IMPORTED,
        CLAIM_DRAFTED,
        CONNECTED,
        REFUSED
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record Result(@NotNull String scope, @NotNull String key, @NotNull Outcome outcome, Long listing, Long review, String detail) {}
}
