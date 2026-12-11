package com.skippit.nausys;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record NausysSyncResponse(@NotNull Long id, @NotNull LocalDateTime insertedAt) {
    public static NausysSyncResponse from(NausysSync sync) {
        return new NausysSyncResponse(sync.getId(), sync.getInsertedAt());
    }
}
