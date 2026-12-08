package com.skippit.dto.product.crew;

import com.skippit.model.language.Language;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CrewLanguagesEditDto(@NotEmpty(message = "null") List<Language> languages) {
}
