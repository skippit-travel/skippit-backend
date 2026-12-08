package com.skippit.listing;

import com.skippit.reference.TagDto;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SkipperTagsEditDto(@NotEmpty(message = "null") List<TagDto> tags) {
}
