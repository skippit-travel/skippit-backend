package com.skippit.dto.booking;

import com.skippit.validation.groups.booking.CreateBookingSkipperValidation;
import com.skippit.validation.groups.booking.CreateBookingYachtValidation;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookingDto {
    @NotNull(groups = { CreateBookingSkipperValidation.class, CreateBookingYachtValidation.class })
    private Long product;

    @NotNull(groups = { CreateBookingSkipperValidation.class, CreateBookingYachtValidation.class })
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate from;

    @NotNull(groups = { CreateBookingSkipperValidation.class, CreateBookingYachtValidation.class })
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate to;

    @NotNull(groups = { CreateBookingSkipperValidation.class, CreateBookingYachtValidation.class })
    @Min(value = 1, groups = { CreateBookingSkipperValidation.class, CreateBookingYachtValidation.class })
    private Integer guests;

    @NotNull(groups = { CreateBookingSkipperValidation.class })
    private Long departure;

    private String message;
}
