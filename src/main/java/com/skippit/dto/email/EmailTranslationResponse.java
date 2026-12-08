package com.skippit.dto.email;

import com.skippit.model.base.Status;
import com.skippit.model.email.EmailTranslation;

public record EmailTranslationResponse(Long id, Status status, String subject, String body) {
    public static EmailTranslationResponse from(EmailTranslation translation) {
        return new EmailTranslationResponse(
                translation.getId(),
                translation.getStatus(),
                translation.getSubject(),
                translation.getBody()
        );
    }
}
