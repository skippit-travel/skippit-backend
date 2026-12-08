package com.skippit.dto.product.skipper;

import com.skippit.validation.constraints.IsAdult;

import java.time.LocalDate;

public record SkipperBirthEditDto(@IsAdult LocalDate birthday) {
}
