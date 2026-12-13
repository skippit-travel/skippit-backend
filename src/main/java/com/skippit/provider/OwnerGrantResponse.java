package com.skippit.provider;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record OwnerGrantResponse(
        @NotNull Long id,
        @NotNull ProviderType provider,
        @NotNull String account,
        String note,
        @NotNull GrantState state,
        @NotNull Integer vessels,
        @NotNull Boolean canImport,
        @NotNull Boolean canSync,
        @NotNull Boolean canBook,
        @NotNull Boolean presentation,
        @NotNull Boolean calendar,
        @NotNull Boolean usable,
        String reason,
        LocalDateTime decidedAt,
        LocalDateTime consentedAt
) {
    public static OwnerGrantResponse from(ProviderGrant grant) {
        boolean granted = grant.getState() == GrantState.GRANTED;
        return new OwnerGrantResponse(
                grant.getId(),
                grant.getProvider(),
                grant.getAccount(),
                grant.getNote(),
                grant.getState(),
                granted ? grant.getVessels().size() : 0,
                granted && grant.permitsOnce(),
                granted && grant.permitsSync(),
                granted && grant.permitsBooking(),
                granted && grant.isPresentation(),
                granted && grant.isCalendar(),
                grant.isUsable(),
                grant.getReason(),
                grant.getDecidedAt(),
                grant.getConsentedAt()
        );
    }
}
