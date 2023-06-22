package com.tnt.skipper.dto.book;

import com.tnt.skipper.model.availability.AvailabilityPeriod;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class CreateSkipperBookingParams implements CreateBookingParams {
    private Long account;
    private List<LocalDate> dates;
    private List<AvailabilityPeriod> availabilities;
}
