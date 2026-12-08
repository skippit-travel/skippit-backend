package com.skippit.listing;

import com.skippit.reference.Language;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SkipperLanguagesEditDto(@NotEmpty(message = "null") List<Language> languages) {
}
