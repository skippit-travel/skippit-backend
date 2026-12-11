package com.skippit.review;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ReviewResponse(@NotNull Long id, @NotNull Integer rating, String description, @NotNull ReviewerResponse user, @NotNull LocalDateTime insertedAt) {
    public static ReviewResponse from(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getDescription(),
                ReviewerResponse.from(review.getUser()),
                review.getInsertedAt()
        );
    }
}
