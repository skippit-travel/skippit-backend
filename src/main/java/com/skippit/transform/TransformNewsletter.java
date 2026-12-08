package com.skippit.transform;

import com.skippit.dto.newsletter.LaunchNewsletterDto;
import com.skippit.model.newsletter.Newsletter;

import java.util.UUID;

public class TransformNewsletter {
    private TransformNewsletter() {}

    public static Newsletter fromDto(LaunchNewsletterDto dto) {
        Newsletter entity = new Newsletter();
        entity.setEmail(dto.getEmail());
        entity.setSkipperTypes(dto.getCrewTypes());
        entity.setUnsubscribeToken(UUID.randomUUID().toString());
        return entity;
    }
}
