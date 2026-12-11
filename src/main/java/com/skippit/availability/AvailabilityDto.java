package com.skippit.availability;

public record AvailabilityDto(Integer minDays, Integer maxDays, Boolean requireApproval) {
}
