package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record OwnerReviewSummaryResponse(
        @NotNull Long id,
        @NotNull ReviewKind kind,
        @NotNull ReviewState state,
        String reason,
        LocalDateTime submittedAt,
        LocalDateTime decidedAt,
        @NotNull Integer proofs,
        ReviewProposal proposal
) {
    public static OwnerReviewSummaryResponse from(OwnershipReview review) {
        if (review == null) return null;
        return new OwnerReviewSummaryResponse(review.getId(), review.getKind(), review.getState(), review.getReason(),
                review.getSubmittedAt(), review.getDecidedAt(), review.getProofs().size(), review.getProposal());
    }
}
