package com.tnt.skipper.utils;

import org.thymeleaf.util.StringUtils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

/**
 *
 * @author TnT
 *
 */
public class DateUtils {

    /**
     * Private constructor to hide tha public implicit one
     */
    private DateUtils() {}

    /**
     * Get the ZoneId based on the given timezone.
     *
     * @param timezone The timezone to get the ZoneId for. Can be an empty string or null.
     * @return ZoneId
     */
    public static ZoneId getZoneId(String timezone) {
        return StringUtils.isEmpty(timezone)
                ? TimeZone.getDefault().toZoneId()
                : ZoneId.of(timezone);
    }

    /**
     * Get the current date in the specified timezone.
     *
     * @param timezone The timezone to get the date for. Can be an empty string or null.
     * @return LocalDate
     */
    public static LocalDate nowZoned(String timezone) {
        return LocalDate.now(getZoneId(timezone));
    }

    /**
     * Get list of days first being {@param start} and last a day before {@param stop}
     *
     * @param start First day of the range
     * @param stop The next day of last day of the range
     * @return List of days
     */
    public static List<LocalDate> getDaysRangeStartInclusiveStopExclusive(LocalDate start, LocalDate stop) {
        if ( start == null || stop == null ) return new ArrayList<>();
        List<LocalDate> localDates = new ArrayList<>();
        LocalDate localDate = start;
        while ( localDate.isBefore( stop ) ) {
            localDates.add( localDate );
            localDate = localDate.plusDays( 1 );
        }
        return localDates;
    }

    /**
     * Get list of days first being {@param start} and last {@param stop}
     *
     * @param start First day of the range
     * @param stop Last day of the range
     * @return List of days
     */
    public static List<LocalDate> getDaysRangeInclusive(LocalDate start, LocalDate stop) {
        List<LocalDate> localDates = new ArrayList<>();
        LocalDate localDate = start;
        while ( !localDate.isAfter( stop ) ) {
            localDates.add( localDate );
            localDate = localDate.plusDays( 1 );
        }
        return localDates;
    }

    public static List<LocalDate> getDateRangeInclusive(LocalDate startDate, LocalDate endDate) {
        return startDate
            .datesUntil(endDate.plusDays(1))
            .toList();
    }
}
