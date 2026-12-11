package com.skippit.reference;

import com.skippit.common.Status;

public record AdminQualificationDto(Status status, String title, String country, QualificationType type) {
}
