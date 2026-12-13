package com.skippit.provider;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ConnectionHealthResponse(
        @NotNull Long connectionId,
        LocalDateTime lastAttemptAt,
        LocalDateTime lastCompleteAt,
        Long hoursSinceComplete,
        int supplierYachts,
        @NotNull @JsonInclude Map<String, Integer> outcomes,
        int listings,
        long searchable,
        int staleListings,
        long openReviews,
        @NotNull @JsonInclude List<String> warnings,
        @NotNull @JsonInclude List<Scope> scopes,
        @NotNull @JsonInclude List<ImportRunResponse> runs
) {
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record Scope(
            @NotNull Long id,
            @NotNull ImportScopeKind kind,
            @NotNull String scope,
            LocalDateTime lastAttemptAt,
            LocalDateTime lastSuccessAt,
            String failure,
            LocalDateTime failedAt,
            int records,
            boolean acceptLoss,
            @NotNull @JsonInclude Map<String, Integer> outcomes
    ) {
        static Scope from(ImportScope scope) {
            return new Scope(scope.getId(), scope.getKind(), scope.getScope(), scope.getLastAttemptAt(), scope.getLastSuccessAt(),
                    scope.getFailure(), scope.getFailedAt(), scope.getRecords(), scope.isAcceptLoss(), scope.getOutcomes());
        }
    }
}
