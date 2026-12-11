package com.skippit.reference;

import com.skippit.common.Status;

public record LanguageDto(Status status, String iso, String code, String description) {
}
