package com.tnt.skipper.model.product.yacht;

import lombok.*;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YachtCheckInPeriods implements Serializable {
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private List<DayOfWeek> checkInDays;
    private List<DayOfWeek> checkOutDays;
}
