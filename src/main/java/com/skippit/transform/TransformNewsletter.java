package com.skippit.transform;

import com.skippit.dto.newsletter.LaunchNewsletterDto;
import com.skippit.dto.newsletter.NewsletterDto;
import com.skippit.model.newsletter.Newsletter;

import java.util.UUID;

public class TransformNewsletter {
    private TransformNewsletter() {}

    public static NewsletterDto toDtoAdmin(Newsletter entity) {
        return NewsletterDto.builder()
                .id(entity.getId())
                .insertedAt(entity.getInsertedAt())
                .type(entity.getType())
                .email(entity.getEmail())
                .unsubscribeToken(entity.getUnsubscribeToken())
                .crewTypes(entity.getCrewTypes())
                .build();
    }

    public static Newsletter fromDto(LaunchNewsletterDto dto) {
        Newsletter entity = new Newsletter();
        entity.setEmail(dto.getEmail());
        entity.setCrewTypes(dto.getCrewTypes());
        entity.setUnsubscribeToken(UUID.randomUUID().toString());
        return entity;
    }
}
