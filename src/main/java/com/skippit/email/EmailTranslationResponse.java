package com.skippit.email;

import com.skippit.common.Status;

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
