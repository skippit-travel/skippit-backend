package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminReviewTeaserResponse(
        @NotNull Long id,
        @NotNull ReviewKind kind,
        @NotNull ReviewState state,
        @NotNull Long listing,
        String listingName,
        @NotNull String owner,
        LocalDateTime submittedAt,
        LocalDateTime decidedAt
) {
    public static AdminReviewTeaserResponse from(OwnershipReview review) {
        return new AdminReviewTeaserResponse(review.getId(), review.getKind(), review.getState(), review.getYacht().getId(), review.getYacht().getName(),
                review.getOwner().getName(true), review.getSubmittedAt(), review.getDecidedAt());
    }
}
