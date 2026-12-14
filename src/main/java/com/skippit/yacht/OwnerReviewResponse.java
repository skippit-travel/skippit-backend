package com.skippit.yacht;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.provider.ProviderType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record OwnerReviewResponse(
        @NotNull Long id,
        @NotNull ReviewKind kind,
        @NotNull ReviewState state,
        @NotNull Long listing,
        String listingName,
        ProviderType provider,
        String externalKey,
        ReviewProposal proposal,
        String note,
        String reason,
        LocalDateTime submittedAt,
        LocalDateTime decidedAt,
        @NotNull @JsonInclude List<ProofResponse> proofs,
        @NotNull @JsonInclude List<ReviewEventResponse> events
) {
    public static OwnerReviewResponse from(OwnershipReview review) {
        return new OwnerReviewResponse(
                review.getId(),
                review.getKind(),
                review.getState(),
                review.getYacht().getId(),
                review.getYacht().getName(),
                review.getGrant() == null ? null : review.getGrant().getProvider(),
                review.getExternalKey(),
                review.getProposal(),
                review.getNote(),
                review.getReason(),
                review.getSubmittedAt(),
                review.getDecidedAt(),
                review.getProofs().stream().map(ProofResponse::from).toList(),
                review.getEvents().stream().map(ReviewEventResponse::from).toList()
        );
    }
}
