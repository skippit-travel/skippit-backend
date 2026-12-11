package com.skippit.email;

import com.skippit.common.Status;
import jakarta.validation.constraints.NotNull;

public record EmailTranslationResponse(@NotNull Long id, Status status, @NotNull String subject, @NotNull String body) {
    public static EmailTranslationResponse from(EmailTranslation translation) {
        return new EmailTranslationResponse(
                translation.getId(),
                translation.getStatus(),
                translation.getSubject(),
                translation.getBody()
        );
    }
}
