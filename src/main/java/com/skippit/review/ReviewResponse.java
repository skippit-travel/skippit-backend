package com.skippit.review;

public record ReviewResponse(Long id, Integer rating, String description, ReviewerResponse user) {
    public static ReviewResponse from(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getDescription(),
                ReviewerResponse.from(review.getUser())
        );
    }
}
