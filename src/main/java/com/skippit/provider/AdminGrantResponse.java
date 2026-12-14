package com.skippit.provider;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminGrantResponse(
        @NotNull Long id,
        @NotNull Long ownerId,
        @NotNull String ownerName,
        String ownerEmail,
        @NotNull ProviderType provider,
        @NotNull String account,
        String note,
        @NotNull GrantState state,
        Long connection,
        String connectionName,
        @NotNull @JsonInclude List<AdminGrantDto.GrantVesselDto> vessels,
        @NotNull Boolean canImport,
        @NotNull Boolean canSync,
        @NotNull Boolean canBook,
        @NotNull Boolean presentation,
        @NotNull Boolean calendar,
        @NotNull Boolean usable,
        String reason,
        String decidedBy,
        LocalDateTime decidedAt,
        LocalDateTime consentedAt,
        @NotNull LocalDateTime requestedAt
) {
    public static AdminGrantResponse from(ProviderGrant grant) {
        return new AdminGrantResponse(
                grant.getId(),
                grant.getOwner().getId(),
                grant.getOwner().getName(true),
                grant.getOwner().getCredentials().findContactEmail().orElse(null),
                grant.getProvider(),
                grant.getAccount(),
                grant.getNote(),
                grant.getState(),
                grant.getConnection() == null ? null : grant.getConnection().getId(),
                grant.getConnection() == null ? null : grant.getConnection().getName(),
                grant.getVessels().stream()
                        .sorted(Comparator.comparing(GrantedVessel::scope).thenComparing(GrantedVessel::key))
                        .map(vessel -> new AdminGrantDto.GrantVesselDto(vessel.scope(), vessel.key()))
                        .toList(),
                grant.isCanImport(),
                grant.isCanSync(),
                grant.isCanBook(),
                grant.isPresentation(),
                grant.isCalendar(),
                grant.isUsable(),
                grant.getReason(),
                grant.getDecidedBy() == null ? null : grant.getDecidedBy().getName(true),
                grant.getDecidedAt(),
                grant.getConsentedAt(),
                grant.getInsertedAt()
        );
    }
}
