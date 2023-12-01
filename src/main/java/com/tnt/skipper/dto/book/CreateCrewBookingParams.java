package com.tnt.skipper.dto.book;

import com.tnt.skipper.model.availability.AvailabilityPeriod;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class CreateCrewBookingParams implements CreateBookingParams {
    private Long crew;
    private List<LocalDate> dates;
    private List<AvailabilityPeriod> availabilities;
}
