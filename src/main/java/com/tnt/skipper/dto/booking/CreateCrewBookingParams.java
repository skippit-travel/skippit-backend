package com.tnt.skipper.dto.booking;

import com.tnt.skipper.model.availability.AvailabilityDate;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class CreateCrewBookingParams implements CreateBookingParams {
    private Long crew;
    private Integer guests;
    private List<LocalDate> dates;
    private List<AvailabilityDate> availabilities;
}
