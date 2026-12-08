package com.skippit.dto.admin;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.admin.NausysSync;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record NausysSyncResponse(Long id, LocalDateTime insertedAt) {
    public static NausysSyncResponse from(NausysSync sync) {
        return new NausysSyncResponse(sync.getId(), sync.getInsertedAt());
    }
}
