package com.skippit.yacht;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record OwnerPhotoOrderDto(@NotNull List<@NotNull Long> photos) {
}
