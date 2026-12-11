package com.skippit.review;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ReviewDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private SkipperRef crew;

    @Valid
    @NotNull(message = "validation.error.booking.null")
    private BookingRef booking;

    @NotNull(message = "validation.error.rating.null")
    @Min(value = 1, message = "validation.error.rating.less-than-min")
    @Max(value = 5, message = "validation.error.rating.more-than-max")
    private Integer rating;

    @NotBlank(message = "validation.error.description.null")
    @Size(max = 1000, message = "validation.error.description.more-than-max")
    private String description;

    public record SkipperRef(Long id) {
    }

    public record BookingRef(@NotNull(message = "validation.error.booking.null") Long id) {
    }
}
