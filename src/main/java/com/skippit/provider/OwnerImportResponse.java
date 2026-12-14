package com.skippit.provider;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record OwnerImportResponse(@NotNull List<ImportResult> results) {
    public enum ImportResultOutcome {
        IMPORTED,
        CLAIM_DRAFTED,
        CONNECTED,
        REFUSED
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record ImportResult(@NotNull String scope, @NotNull String key, @NotNull ImportResultOutcome outcome, Long listing, Long review, String detail) {}
}
