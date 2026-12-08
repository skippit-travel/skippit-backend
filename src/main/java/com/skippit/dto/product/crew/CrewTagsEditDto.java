package com.skippit.dto.product.crew;

import com.skippit.dto.general.TagDto;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CrewTagsEditDto(@NotEmpty(message = "null") List<TagDto> tags) {
}
