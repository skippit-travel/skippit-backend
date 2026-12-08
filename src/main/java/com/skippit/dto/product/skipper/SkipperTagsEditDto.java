package com.skippit.dto.product.skipper;

import com.skippit.dto.general.TagDto;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SkipperTagsEditDto(@NotEmpty(message = "null") List<TagDto> tags) {
}
