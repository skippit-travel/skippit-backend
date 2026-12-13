package com.skippit.provider;

import jakarta.validation.constraints.NotNull;

public record ImportRunResponse(
        @NotNull Long id,
        @NotNull ImportMode mode,
        @NotNull String scope,
        int received,
        int created,
        int updated,
        int held,
        int withdrawn,
        int skipped
) {
    public static ImportRunResponse from(ImportRun run) {
        return new ImportRunResponse(run.getId(), run.getMode(), run.getScope(), run.getReceived(), run.getCreated(),
                run.getUpdated(), run.getHeld(), run.getWithdrawn(), run.getSkipped());
    }
}
