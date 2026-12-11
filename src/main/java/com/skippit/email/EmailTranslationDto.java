package com.skippit.email;

import com.skippit.common.Status;
import jakarta.validation.constraints.NotEmpty;

public record EmailTranslationDto(
        Status status,
        @NotEmpty(message = "email.translation.subject.null") String subject,
        @NotEmpty(message = "email.translation.body.null") String body
) {
}
