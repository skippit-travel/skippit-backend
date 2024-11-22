package com.skippit.dto.booking;

import com.skippit.model.availability.AvailabilityDate;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class CreateProductBookingParams implements CreateBookingParams {
    private Long product;
    private Integer guests;
    private List<LocalDate> dates;
    private List<AvailabilityDate> availabilities;
}
