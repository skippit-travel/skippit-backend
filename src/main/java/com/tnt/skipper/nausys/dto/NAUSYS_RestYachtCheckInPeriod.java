package com.tnt.skipper.nausys.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class NAUSYS_RestYachtCheckInPeriod {
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate dateFrom;
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate dateTo;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private Integer minimalReservationDuration;
    private Boolean checkInMonday;
    private Boolean checkInTuesday;
    private Boolean checkInWednesday;
    private Boolean checkInThursday;
    private Boolean checkInFriday;
    private Boolean checkInSaturday;
    private Boolean checkInSunday;
    private Boolean checkOutMonday;
    private Boolean checkOutTuesday;
    private Boolean checkOutWednesday;
    private Boolean checkOutThursday;
    private Boolean checkOutFriday;
    private Boolean checkOutSaturday;
    private Boolean checkOutSunday;

    public DayOfWeek getCheckInDay() {
        if (Boolean.TRUE.equals(checkInMonday)) return DayOfWeek.MONDAY;
        if (Boolean.TRUE.equals(checkInTuesday)) return DayOfWeek.TUESDAY;
        if (Boolean.TRUE.equals(checkInWednesday)) return DayOfWeek.WEDNESDAY;
        if (Boolean.TRUE.equals(checkInThursday)) return DayOfWeek.THURSDAY;
        if (Boolean.TRUE.equals(checkInFriday)) return DayOfWeek.FRIDAY;
        if (Boolean.TRUE.equals(checkInSaturday)) return DayOfWeek.SATURDAY;
        if (Boolean.TRUE.equals(checkInSunday)) return DayOfWeek.SUNDAY;
        return null;
    }

    public DayOfWeek getCheckOutDay() {
        if (Boolean.TRUE.equals(checkOutMonday)) return DayOfWeek.MONDAY;
        if (Boolean.TRUE.equals(checkOutTuesday)) return DayOfWeek.TUESDAY;
        if (Boolean.TRUE.equals(checkOutWednesday)) return DayOfWeek.WEDNESDAY;
        if (Boolean.TRUE.equals(checkOutThursday)) return DayOfWeek.THURSDAY;
        if (Boolean.TRUE.equals(checkOutFriday)) return DayOfWeek.FRIDAY;
        if (Boolean.TRUE.equals(checkOutSaturday)) return DayOfWeek.SATURDAY;
        if (Boolean.TRUE.equals(checkOutSunday)) return DayOfWeek.SUNDAY;
        return null;
    }
}
