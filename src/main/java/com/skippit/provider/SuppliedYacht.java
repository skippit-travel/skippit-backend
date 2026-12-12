package com.skippit.provider;

import com.skippit.location.Place;
import com.skippit.yacht.SailType;
import com.skippit.yacht.SteeringType;
import com.skippit.yacht.VesselEquipment;
import com.skippit.yacht.YachtImage;
import com.skippit.yacht.YachtModel;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

public record SuppliedYacht(
        String key,
        Operator operator,
        Specs specs,
        Integer maxPersons,
        String mainPhoto,
        List<YachtImage> photos,
        Schedule schedule,
        List<Rate> rates,
        Boolean requireApproval,
        Integer minDays,
        Integer maxDays
) {
    public record Operator(String key, String name, String phone, String email) {}

    public record Specs(
            String name,
            YachtModel model,
            SailType sailType,
            SteeringType steeringType,
            Float draught,
            Float enginePower,
            Long genoaTypeId,
            Integer fuelTank,
            Integer waterTank,
            Integer wc,
            Integer cabins,
            Integer berths,
            List<VesselEquipment> equipment
    ) {}

    public record Schedule(Place departure, LocalTime checkInTime, LocalTime checkOutTime, Set<DayOfWeek> checkInDays, Set<DayOfWeek> checkOutDays) {}

    public record Rate(LocalDate date, int amount, String currency) {}
}
