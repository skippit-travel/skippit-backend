package com.skippit.provider;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.common.Status;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AdminPlaceReviewResponse(
        @NotNull Long id,
        @NotNull Long connectionId,
        @NotNull String connectionName,
        @NotNull ExternalRefKind kind,
        @NotNull String externalKey,
        String supplierName,
        @NotNull PlaceReviewReason reason,
        @NotNull String detail,
        @NotNull Boolean open,
        String country,
        String region,
        @NotNull @JsonInclude List<Candidate> candidates,
        @NotNull @JsonInclude List<String> affected,
        String resolution,
        LocalDateTime resolvedAt
) {
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public record Candidate(@NotNull String ref, @NotNull String name, @NotNull String kind, @NotNull @JsonInclude List<String> ancestors) {}

    static AdminPlaceReviewResponse from(PlaceReview review, List<Candidate> candidates) {
        return new AdminPlaceReviewResponse(
                review.getId(),
                review.getConnection().getId(),
                review.getConnection().getName(),
                review.getKind(),
                review.getExternalKey(),
                review.getSupplierName(),
                review.getReason(),
                review.getDetail(),
                review.getStatus() == Status.ACTIVE,
                review.getCountry() == null ? null : review.getCountry().getIso(),
                review.getRegion() == null ? null : review.getRegion().getName().getTextEN(),
                candidates,
                review.getAffected(),
                review.getResolution(),
                review.getResolvedAt()
        );
    }
}
