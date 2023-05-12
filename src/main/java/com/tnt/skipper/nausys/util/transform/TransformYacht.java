package com.tnt.skipper.nausys.util.transform;

import com.tnt.skipper.model.product.Yacht;
import com.tnt.skipper.nausys.dto.NAUSYS_RestYacht;
import com.tnt.skipper.nausys.dto.NAUSYS_RestYachtCheckInPeriod;

import java.time.DayOfWeek;

public class TransformYacht {

    /**
     * Private constructor to hide the public implicit one
     */
    private TransformYacht() {}

    public static Yacht fromNausys(NAUSYS_RestYacht dto) {
        return Yacht.builder()
                .nausysId(dto.getId())
                .name(dto.getName())
                .modelId(dto.getYachtModelId())
//                .beam()
//                .length()
                .draught(dto.getDraft())
                .enginePower(dto.getEnginePower())
                .sailTypeId(dto.getSailTypeId())
                .genoaTypeId(dto.getGenoaTypeId())
                .fuelTank(dto.getFuelTank())
                .waterTank(dto.getWaterTank())
                .wc(dto.getWc())
                .cabins(dto.getCabins())
                .berths(dto.getBerthsTotal())
                .maxPersons(dto.getMaxPersons())
                .checkInTime(dto.getCheckInPeriods().get(0).getCheckInTime())
                .checkOutTime(dto.getCheckInPeriods().get(0).getCheckOutTime())
                .checkInDay(TransformYacht.getCheckInDay(dto.getCheckInPeriods().get(0)))
                .checkOutDay(TransformYacht.getCheckOutDay(dto.getCheckInPeriods().get(0)))
                .mainImage(dto.getMainPictureUrl())
                .build();
    }

    private static DayOfWeek getCheckInDay(NAUSYS_RestYachtCheckInPeriod period) {
        if (period == null) return null;
        if (period.getCheckInMonday()) return DayOfWeek.MONDAY;
        if (period.getCheckInTuesday()) return DayOfWeek.TUESDAY;
        if (period.getCheckInWednesday()) return DayOfWeek.WEDNESDAY;
        if (period.getCheckInThursday()) return DayOfWeek.THURSDAY;
        if (period.getCheckInFriday()) return DayOfWeek.FRIDAY;
        if (period.getCheckInSaturday()) return DayOfWeek.SATURDAY;
        if (period.getCheckInSunday()) return DayOfWeek.SUNDAY;
        return null;
    }

    private static DayOfWeek getCheckOutDay(NAUSYS_RestYachtCheckInPeriod period) {
        if (period == null) return null;
        if (period.getCheckOutMonday()) return DayOfWeek.MONDAY;
        if (period.getCheckOutTuesday()) return DayOfWeek.TUESDAY;
        if (period.getCheckOutWednesday()) return DayOfWeek.WEDNESDAY;
        if (period.getCheckOutThursday()) return DayOfWeek.THURSDAY;
        if (period.getCheckOutFriday()) return DayOfWeek.FRIDAY;
        if (period.getCheckOutSaturday()) return DayOfWeek.SATURDAY;
        if (period.getCheckOutSunday()) return DayOfWeek.SUNDAY;
        return null;
    }
}
