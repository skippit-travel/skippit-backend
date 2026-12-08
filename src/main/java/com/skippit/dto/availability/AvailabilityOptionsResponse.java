package com.skippit.dto.availability;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.availability.Availability;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AvailabilityOptionsResponse(Long id, Integer minDays, Integer maxDays, Boolean requireApproval) {
    public static AvailabilityOptionsResponse from(Availability availability) {
        var source = availability != null ? availability : new Availability();
        return new AvailabilityOptionsResponse(
                source.getId(),
                source.getMinDays(),
                source.getMaxDays(),
                source.getRequireApproval()
        );
    }
}
