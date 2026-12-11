package com.skippit.newsletter;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.skipper.CrewType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record NewsletterResponse(
        @NotNull Long id,
        @NotNull LocalDateTime insertedAt,
        @NotNull NewsletterType type,
        @NotNull String email,
        String unsubscribeToken,
        List<CrewType> crewTypes,
        LocalDateTime confirmedAt
) {
    public static NewsletterResponse from(Newsletter newsletter) {
        return new NewsletterResponse(
                newsletter.getId(),
                newsletter.getInsertedAt(),
                newsletter.getType(),
                newsletter.getEmail(),
                newsletter.getUnsubscribeToken(),
                newsletter.getCrewTypes(),
                newsletter.getConfirmedAt()
        );
    }
}
