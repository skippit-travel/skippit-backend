package com.skippit.nausys;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record NausysSyncResponse(Long id, LocalDateTime insertedAt) {
    public static NausysSyncResponse from(NausysSync sync) {
        return new NausysSyncResponse(sync.getId(), sync.getInsertedAt());
    }
}
