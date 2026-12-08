package com.skippit.dto.newsletter;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.newsletter.Newsletter;
import com.skippit.model.newsletter.NewsletterType;
import com.skippit.model.product.skipper.SkipperType;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record NewsletterResponse(
        Long id,
        LocalDateTime insertedAt,
        NewsletterType type,
        String email,
        String unsubscribeToken,
        List<SkipperType> crewTypes
) {
    public static NewsletterResponse from(Newsletter newsletter) {
        return new NewsletterResponse(
                newsletter.getId(),
                newsletter.getInsertedAt(),
                newsletter.getType(),
                newsletter.getEmail(),
                newsletter.getUnsubscribeToken(),
                newsletter.getSkipperTypes()
        );
    }
}
