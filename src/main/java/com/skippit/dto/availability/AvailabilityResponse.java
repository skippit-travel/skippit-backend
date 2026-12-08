package com.skippit.dto.availability;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.skippit.model.availability.Availability;
import com.skippit.utils.DateUtils;

import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record AvailabilityResponse(
        Long id,
        Integer minDays,
        Integer maxDays,
        Boolean requireApproval,
        List<AvailabilityDateResponse> dates
) {
    public static AvailabilityResponse from(Availability availability, String timezone) {
        var source = availability != null ? availability : new Availability();
        LocalDate now = DateUtils.nowZoned(timezone);
        return new AvailabilityResponse(
                source.getId(),
                source.getMinDays(),
                source.getMaxDays(),
                source.getRequireApproval(),
                source.getDates()
                        .stream()
                        .filter(date -> !date.getDate().isBefore(now))
                        .map(AvailabilityDateResponse::from)
                        .toList()
        );
    }
}
