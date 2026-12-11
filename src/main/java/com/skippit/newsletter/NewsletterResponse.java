package com.skippit.newsletter;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.skipper.CrewType;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record NewsletterResponse(
        Long id,
        LocalDateTime insertedAt,
        NewsletterType type,
        String email,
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
