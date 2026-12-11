package com.skippit.review;

import jakarta.validation.constraints.NotNull;

public record ReviewResponse(@NotNull Long id, @NotNull Integer rating, String description, @NotNull ReviewerResponse user) {
    public static ReviewResponse from(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getDescription(),
                ReviewerResponse.from(review.getUser())
        );
    }
}
