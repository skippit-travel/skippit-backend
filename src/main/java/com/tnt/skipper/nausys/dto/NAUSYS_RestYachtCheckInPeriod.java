package com.tnt.skipper.nausys.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class NAUSYS_RestYachtCheckInPeriod {
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate dateFrom;
    @JsonDeserialize(using=CustomDateDeserializer.class)
    private LocalDate dateTo;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private Integer minimalReservationDuration;
    private Integer minimumShortPeriodDuration;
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

    public List<DayOfWeek> getCheckInDays() {
        List<DayOfWeek> checkInDays = new ArrayList<>();
        if (Boolean.TRUE.equals(checkInMonday)) checkInDays.add(DayOfWeek.MONDAY);
        if (Boolean.TRUE.equals(checkInTuesday)) checkInDays.add(DayOfWeek.TUESDAY);
        if (Boolean.TRUE.equals(checkInWednesday)) checkInDays.add(DayOfWeek.WEDNESDAY);
        if (Boolean.TRUE.equals(checkInThursday)) checkInDays.add(DayOfWeek.THURSDAY);
        if (Boolean.TRUE.equals(checkInFriday)) checkInDays.add(DayOfWeek.FRIDAY);
        if (Boolean.TRUE.equals(checkInSaturday)) checkInDays.add(DayOfWeek.SATURDAY);
        if (Boolean.TRUE.equals(checkInSunday)) checkInDays.add(DayOfWeek.SUNDAY);
        return checkInDays;
    }

    public List<DayOfWeek> getCheckOutDays() {
        List<DayOfWeek> checkOutDays = new ArrayList<>();
        if (Boolean.TRUE.equals(checkOutMonday)) checkOutDays.add(DayOfWeek.MONDAY);
        if (Boolean.TRUE.equals(checkOutTuesday)) checkOutDays.add(DayOfWeek.TUESDAY);
        if (Boolean.TRUE.equals(checkOutWednesday)) checkOutDays.add(DayOfWeek.WEDNESDAY);
        if (Boolean.TRUE.equals(checkOutThursday)) checkOutDays.add(DayOfWeek.THURSDAY);
        if (Boolean.TRUE.equals(checkOutFriday)) checkOutDays.add(DayOfWeek.FRIDAY);
        if (Boolean.TRUE.equals(checkOutSaturday)) checkOutDays.add(DayOfWeek.SATURDAY);
        if (Boolean.TRUE.equals(checkOutSunday)) checkOutDays.add(DayOfWeek.SUNDAY);
        return checkOutDays;
    }
}
