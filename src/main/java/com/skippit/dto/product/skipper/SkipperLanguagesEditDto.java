package com.skippit.dto.product.skipper;

import com.skippit.model.language.Language;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SkipperLanguagesEditDto(@NotEmpty(message = "null") List<Language> languages) {
}
