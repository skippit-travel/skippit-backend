package com.skippit.provider;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminConnectionResponse(
        @NotNull Long id,
        @NotNull ProviderType provider,
        @NotNull String name,
        @NotNull String account,
        Long owner,
        boolean canImport,
        boolean canSync,
        boolean canBook,
        @NotNull Status status,
        String failure,
        LocalDateTime failedAt
) {
    public static AdminConnectionResponse from(ProviderConnection connection) {
        return new AdminConnectionResponse(
                connection.getId(),
                connection.getProvider(),
                connection.getName(),
                connection.getAccount(),
                connection.getOwner() != null ? connection.getOwner().getId() : null,
                connection.isCanImport(),
                connection.isCanSync(),
                connection.isCanBook(),
                connection.getStatus(),
                connection.getFailure(),
                connection.getFailedAt()
        );
    }
}
