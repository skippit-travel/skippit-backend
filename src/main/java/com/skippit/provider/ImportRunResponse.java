package com.skippit.provider;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ImportRunResponse(
        @NotNull Long id,
        @NotNull ImportMode mode,
        @NotNull String scope,
        ImportScopeKind kind,
        ImportTrigger trigger,
        ImportOutcome outcome,
        String failure,
        LocalDateTime startedAt,
        LocalDateTime finishedAt,
        int received,
        int created,
        int updated,
        int held,
        int withdrawn,
        int skipped
) {
    public static ImportRunResponse from(ImportRun run) {
        return new ImportRunResponse(run.getId(), run.getMode(), run.getScope(), run.getKind(), run.getTrigger(), run.getOutcome(),
                run.getFailure(), run.getInsertedAt(), run.getFinishedAt(), run.getReceived(), run.getCreated(),
                run.getUpdated(), run.getHeld(), run.getWithdrawn(), run.getSkipped());
    }
}
