package com.skippit.booking;

import com.skippit.location.GeoRef;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.UUID;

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

    @NotNull(groups = { CreateBookingSkipperValidation.class, CreateBookingYachtValidation.class })
    @Pattern(regexp = GeoRef.PATTERN, groups = { CreateBookingSkipperValidation.class, CreateBookingYachtValidation.class })
    private String departure;

    private String message;

    @NotNull(groups = { CreateBookingYachtValidation.class })
    private UUID quote;
}
