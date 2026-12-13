package com.skippit.common;

import org.thymeleaf.util.StringUtils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TimeZone;

public class DateUtils {
    private DateUtils() {}

    public static ZoneId getZoneId(String timezone) {
        return StringUtils.isEmpty(timezone)
                ? TimeZone.getDefault().toZoneId()
                : ZoneId.of(timezone);
    }

    public static LocalDate nowZoned(String timezone) {
        return LocalDate.now(getZoneId(timezone));
    }

    public static List<LocalDate> getDateRangeInclusive(LocalDate start, LocalDate end) {
        if ( start == null || end == null ) {
            return new ArrayList<>();
        }
        if (start.isEqual(end)) {
            return Collections.singletonList(start);
        }
        return start
            .datesUntil(end.plusDays(1))
            .toList();
    }
}
