package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import com.skippit.provider.ProviderType;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminReviewResponse(
        @NotNull OwnerReviewResponse review,
        @NotNull Long ownerId,
        @NotNull String ownerName,
        String ownerEmail,
        @NotNull ListingManager manager,
        Long managerId,
        String managerName,
        @NotNull Status listingStatus,
        @NotNull Integer revision,
        Integer submittedRevision,
        @NotNull Boolean stale,
        @NotNull OwnerYachtResponse listing,
        ReviewClaim claim,
        @NotNull @JsonInclude List<ReviewMatch> matches,
        @NotNull @JsonInclude List<String> conflicts
) {
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record ReviewClaim(@NotNull Long grant, @NotNull ProviderType provider, @NotNull String connection, @NotNull String scope, @NotNull String key,
                        String suppliedName, String suppliedModel, @NotNull Boolean knownToListing) {}

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record ReviewMatch(@NotNull Long listing, @NotNull String name, String model, @NotNull Status status, @NotNull ListingManager manager,
                        String managerName, @NotNull Integer references, @NotNull String reason) {}
}
