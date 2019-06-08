package com.tnt.skipper.utils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
public class DateUtils {

    public static List<LocalDate> getDateRange(LocalDate start, LocalDate stop) {
        List<LocalDate> days = new ArrayList<>();
        LocalDate current = start;
        while ( !current.isAfter(stop) ) {
            days.add(current);
            current = current.plusDays(1);
        }
        return days;
    }
}
