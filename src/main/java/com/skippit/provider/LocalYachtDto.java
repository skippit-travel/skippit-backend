package com.skippit.provider;

import com.skippit.location.GeoRef;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

public record LocalYachtDto(
        @NotBlank String key,
        @Valid Operator operator,
        @NotBlank String name,
        Long model,
        Long sailType,
        Long steeringType,
        Float draught,
        Float enginePower,
        Integer fuelTank,
        Integer waterTank,
        Integer wc,
        Integer cabins,
        Integer berths,
        List<@Valid Equipment> equipment,
        @Min(1) Integer maxPersons,
        List<@NotBlank String> photos,
        @NotNull @Pattern(regexp = GeoRef.PATTERN) String departure,
        LocalTime checkInTime,
        LocalTime checkOutTime,
        Set<DayOfWeek> checkInDays,
        Set<DayOfWeek> checkOutDays,
        List<@Valid Rate> rates,
        Boolean requireApproval,
        @Min(1) Integer minDays,
        @Min(1) Integer maxDays
) {
    public record Operator(@NotBlank String key, @NotBlank String name, String phone, String email) {}

    public record Equipment(@NotNull Long id, Integer quantity) {}

    public record Rate(@NotNull LocalDate from, @NotNull LocalDate to, @NotNull @Min(1) Integer amount, @NotBlank String currency) {}
}
