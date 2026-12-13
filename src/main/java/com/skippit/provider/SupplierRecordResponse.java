package com.skippit.provider;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SupplierRecordResponse(
        @NotNull Long id,
        @NotNull String kind,
        @NotNull String scope,
        @NotNull String externalKey,
        String outcome,
        String outcomeDetail,
        @NotNull LocalDateTime retrievedAt,
        @NotNull String payload
) {
    static SupplierRecordResponse from(SupplierRecord record) {
        return new SupplierRecordResponse(record.getId(), record.getKind(), record.getScope(), record.getExternalKey(),
                record.getOutcome(), record.getOutcomeDetail(), record.getRetrievedAt(), record.getPayload());
    }
}
