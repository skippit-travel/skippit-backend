package com.skippit.yacht;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OwnerYachtDetailsDto(
        @NotBlank @Size(max = 120) String name,
        Long category,
        @Size(max = 120) String builder,
        @Size(max = 120) String model,
        @Min(0) @Max(50) Integer cabins,
        @Min(0) @Max(100) Integer berths,
        @Min(0) @Max(50) Integer wc,
        @Positive Float draught,
        @Positive Float enginePower,
        @Min(0) Integer fuelTank,
        @Min(0) Integer waterTank,
        Long sailType,
        Long steeringType,
        @Min(1) @Max(100) Integer maxPersons,
        @NotNull CharterType charterType,
        @Size(max = 5000) String descriptionEn,
        @Size(max = 5000) String descriptionEl,
        List<@Valid OwnerEquipmentDto> equipment
) {
    public record OwnerEquipmentDto(@NotNull Long id, @Min(1) Integer quantity) {}
}
