package com.skippit.dto.booking;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
public class CreateSkipperBookingParams extends CreateProductBookingParams {
    private Long departure;
}
