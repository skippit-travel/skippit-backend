package com.skippit.newsletter;

import java.util.UUID;

public class TransformNewsletter {
    private TransformNewsletter() {}

    public static Newsletter fromDto(LaunchNewsletterDto dto) {
        Newsletter entity = new Newsletter();
        entity.setEmail(dto.getEmail());
        entity.setCrewTypes(dto.getCrewTypes());
        entity.setLocale(dto.getLocale());
        entity.setUnsubscribeToken(UUID.randomUUID().toString());
        return entity;
    }
}
