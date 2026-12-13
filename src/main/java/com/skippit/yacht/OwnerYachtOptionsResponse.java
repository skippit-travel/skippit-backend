package com.skippit.yacht;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record OwnerYachtOptionsResponse(
        @NotNull List<YachtOption> categories,
        @NotNull List<EquipmentOption> equipment,
        @NotNull List<YachtOption> sailTypes,
        @NotNull List<YachtOption> steeringTypes
) {
    public record YachtOption(@NotNull Long id, @NotNull String name) {}

    public record EquipmentOption(@NotNull Long id, @NotNull String name, String category) {}
}
