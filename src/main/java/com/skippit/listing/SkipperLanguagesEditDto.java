package com.skippit.listing;

import com.skippit.common.EntityRef;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SkipperLanguagesEditDto(@NotEmpty(message = "null") List<@Valid EntityRef> languages) {
}
