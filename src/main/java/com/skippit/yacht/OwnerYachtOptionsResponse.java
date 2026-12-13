package com.skippit.yacht;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record OwnerYachtOptionsResponse(
        @NotNull List<Option> categories,
        @NotNull List<EquipmentOption> equipment,
        @NotNull List<Option> sailTypes,
        @NotNull List<Option> steeringTypes
) {
    public record Option(@NotNull Long id, @NotNull String name) {}

    public record EquipmentOption(@NotNull Long id, @NotNull String name, String category) {}
}
