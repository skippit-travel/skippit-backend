package com.skippit.dto.product.crew;

import com.skippit.validation.constraints.IsAdult;

import java.time.LocalDate;

public record CrewBirthEditDto(@IsAdult LocalDate birthday) {
}
