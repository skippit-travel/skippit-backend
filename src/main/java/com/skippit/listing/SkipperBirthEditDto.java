package com.skippit.listing;

import com.skippit.common.IsAdult;

import java.time.LocalDate;

public record SkipperBirthEditDto(@IsAdult LocalDate birthday) {
}
