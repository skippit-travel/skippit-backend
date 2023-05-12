package com.tnt.skipper.nausys.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;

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
}
