package com.skippit.nausys;

import com.skippit.location.Place;
import com.skippit.nausys.dto.NAUSYS_RestYacht;
import com.skippit.nausys.dto.NAUSYS_RestYachtCheckInPeriod;
import com.skippit.nausys.dto.NAUSYS_RestYachtPrice;
import com.skippit.nausys.dto.NAUSYS_RestYachtSeason;
import com.skippit.provider.OperatorBase;
import com.skippit.provider.SuppliedYacht;
import com.skippit.provider.SupplierGeography;
import com.skippit.provider.YachtImporter;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

final class NausysYachtTerms {
    private NausysYachtTerms() {}

    enum Outcome { PUBLISHED, PARTIAL, CLOSED_MARKET, UNRESOLVED_GEOGRAPHY, EXCLUDED, UNSUPPORTED_TERMS, NO_ELIGIBLE_DATES, MALFORMED }

    record Base(long id, long companyId, long locationId, OperatorBase entity, LocalTime checkInTime, LocalTime checkOutTime,
                boolean disabled, LocalDate disabledFrom, LocalDate openFrom, LocalDate closedFrom) {
        boolean openOn(LocalDate day) {
            if (disabled && (disabledFrom == null || !day.isBefore(disabledFrom))) return false;
            if (openFrom != null && day.isBefore(openFrom)) return false;
            return closedFrom == null || day.isBefore(closedFrom);
        }
    }

    record Season(long id, long companyId, LocalDate from, LocalDate to, Set<Long> locations) {}

    record Context(Map<Long, Base> bases, Map<Long, Season> seasons, Map<Long, SupplierGeography.Resolved> places, LocalDate today) {}

    record Terms(List<SuppliedYacht.Schedule> schedules, List<SuppliedYacht.Rate> rates, Outcome outcome, String detail) {}

    private record Night(Place place, Base base, boolean weekly, int amount) {}

    private record Rules(LocalTime checkInTime, LocalTime checkOutTime, Set<DayOfWeek> checkInDays, Set<DayOfWeek> checkOutDays, Integer minNights) {}

    private record Group(Place place, Base base, boolean weekly, Rules rules) {}

    private static final Rules CONFLICTING = new Rules(null, null, Set.of(), Set.of(), null);

    static Terms resolve(NAUSYS_RestYacht yacht, Context context) {
        Set<String> reasons = new LinkedHashSet<>();
        Set<SupplierGeography.Outcome> geography = EnumSet.noneOf(SupplierGeography.Outcome.class);
        List<NAUSYS_RestYachtCheckInPeriod> periods = Objects.requireNonNullElse(yacht.getCheckInPeriods(), List.of());
        if (periods.isEmpty()) {
            return new Terms(List.of(), List.of(), Outcome.UNSUPPORTED_TERMS, "the yacht has no check-in rules");
        }
        Map<LocalDate, Night> nights = new TreeMap<>();
        Set<LocalDate> conflicts = new TreeSet<>();
        for (NAUSYS_RestYachtSeason entry : Objects.requireNonNullElse(yacht.getSeasonSpecificData(), List.<NAUSYS_RestYachtSeason>of())) {
            Season season = entry.getSeasonId() == null ? null : context.seasons().get(entry.getSeasonId());
            if (season == null || season.companyId() != yacht.getCompanyId()) {
                reasons.add("season " + entry.getSeasonId() + " is not a season of the yacht's company");
                continue;
            }
            Base base = base(entry, yacht, context, reasons);
            if (base == null) continue;
            if (!season.locations().isEmpty() && !season.locations().contains(base.locationId())) {
                reasons.add("season " + season.id() + " does not apply at location " + base.locationId());
                continue;
            }
            SupplierGeography.Resolved place = context.places().get(base.locationId());
            if (place == null || place.outcome() != SupplierGeography.Outcome.RESOLVED) {
                geography.add(place == null ? SupplierGeography.Outcome.UNRESOLVED : place.outcome());
                reasons.add(place == null ? "location " + base.locationId() + " is unknown" : place.detail());
                continue;
            }
            for (NAUSYS_RestYachtPrice price : Objects.requireNonNullElse(entry.getPrices(), List.<NAUSYS_RestYachtPrice>of())) {
                addNights(price, season, base, place.point(), context.today(), nights, conflicts, reasons);
            }
        }
        if (!conflicts.isEmpty()) {
            conflicts.forEach(nights::remove);
            reasons.add(conflicts.size() + " days with overlapping seasons or prices are blocked");
        }
        Map<LocalDate, Rules> rules = new HashMap<>();
        int unruled = 0;
        int invalid = 0;
        for (Iterator<LocalDate> days = nights.keySet().iterator(); days.hasNext(); ) {
            LocalDate day = days.next();
            Rules rule = rulesOn(day, periods);
            if (rule == null || rule == CONFLICTING || rule.checkInDays().isEmpty() || rule.checkOutDays().isEmpty()) {
                days.remove();
                if (rule == null) unruled++;
                else invalid++;
                continue;
            }
            rules.put(day, rule);
        }
        if (unruled > 0) reasons.add(unruled + " priced days have no check-in rule");
        if (invalid > 0) reasons.add(invalid + " priced days have no valid check-in or check-out weekday");

        List<SuppliedYacht.Schedule> schedules = new ArrayList<>();
        List<SuppliedYacht.Rate> rates = new ArrayList<>();
        Group current = null;
        LocalDate start = null;
        LocalDate previous = null;
        for (Map.Entry<LocalDate, Night> entry : nights.entrySet()) {
            LocalDate day = entry.getKey();
            Night night = entry.getValue();
            Group group = new Group(night.place(), night.base(), night.weekly(), rules.get(day));
            rates.add(new SuppliedYacht.Rate(day, night.amount(), YachtImporter.CURRENCY));
            if (group.equals(current) && previous.plusDays(1).equals(day)) {
                previous = day;
                continue;
            }
            if (current != null) schedules.add(schedule(current, start, previous));
            current = group;
            start = day;
            previous = day;
        }
        if (current != null) schedules.add(schedule(current, start, previous));

        String detail = reasons.isEmpty() ? null : String.join("; ", reasons);
        if (!schedules.isEmpty()) {
            return new Terms(schedules, rates, reasons.isEmpty() ? Outcome.PUBLISHED : Outcome.PARTIAL, detail);
        }
        Outcome outcome = geography.contains(SupplierGeography.Outcome.UNRESOLVED) ? Outcome.UNRESOLVED_GEOGRAPHY
                : geography.contains(SupplierGeography.Outcome.CLOSED_MARKET) ? Outcome.CLOSED_MARKET
                : geography.contains(SupplierGeography.Outcome.EXCLUDED) ? Outcome.EXCLUDED
                : reasons.isEmpty() ? Outcome.NO_ELIGIBLE_DATES
                : Outcome.UNSUPPORTED_TERMS;
        return new Terms(List.of(), List.of(), outcome, detail == null ? "no future priced days" : detail);
    }

    private static void addNights(NAUSYS_RestYachtPrice price, Season season, Base base, Place place, LocalDate today,
                                  Map<LocalDate, Night> nights, Set<LocalDate> conflicts, Set<String> reasons) {
        if (price.getDateFrom() == null || price.getDateTo() == null || price.getPrice() == null || price.getPrice() <= 0) {
            reasons.add("price " + price.getId() + " is incomplete");
            return;
        }
        if (!YachtImporter.CURRENCY.equals(price.getCurrency())) {
            reasons.add("price " + price.getId() + " is in " + price.getCurrency() + ", not " + YachtImporter.CURRENCY);
            return;
        }
        boolean weekly;
        if ("WEEKLY".equals(price.getType())) weekly = true;
        else if ("DAILY".equals(price.getType())) weekly = false;
        else {
            reasons.add("price " + price.getId() + " has no DAILY or WEEKLY unit");
            return;
        }
        if (price.getLocationsId() != null && !price.getLocationsId().isEmpty() && !price.getLocationsId().contains(base.locationId())) {
            return;
        }
        int amount = Math.round(weekly ? price.getPrice() * 100 / 7 : price.getPrice() * 100);
        LocalDate from = latest(price.getDateFrom(), season.from(), today);
        LocalDate to = price.getDateTo().isBefore(season.to()) ? price.getDateTo() : season.to();
        int closed = 0;
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            if (!base.openOn(day)) {
                closed++;
                continue;
            }
            Night night = new Night(place, base, weekly, amount);
            Night earlier = nights.putIfAbsent(day, night);
            if (earlier != null && !earlier.equals(night)) conflicts.add(day);
        }
        if (closed > 0) reasons.add(closed + " priced days fall outside the opening of base " + base.id());
    }

    private static Base base(NAUSYS_RestYachtSeason entry, NAUSYS_RestYacht yacht, Context context, Set<String> reasons) {
        long company = yacht.getCompanyId();
        if (entry.getBaseId() != null) {
            Base base = context.bases().get(entry.getBaseId());
            if (base == null || base.companyId() != company) {
                reasons.add("base " + entry.getBaseId() + " is not a base of the yacht's company");
                return null;
            }
            if (entry.getLocationId() != null && entry.getLocationId() != base.locationId()) {
                reasons.add("season " + entry.getSeasonId() + " names base " + base.id() + " and another location");
                return null;
            }
            return base;
        }
        Base home = yacht.getBaseId() == null ? null : context.bases().get(yacht.getBaseId());
        if (home != null && home.companyId() != company) home = null;
        if (entry.getLocationId() == null) {
            if (home == null || yacht.getLocationId() != null && yacht.getLocationId() != home.locationId()) {
                reasons.add("season " + entry.getSeasonId() + " has no base and the yacht's own base is not consistent");
                return null;
            }
            return home;
        }
        if (home != null && home.locationId() == entry.getLocationId()) return home;
        List<Base> atLocation = context.bases().values().stream()
                .filter(base -> base.companyId() == company && base.locationId() == entry.getLocationId())
                .toList();
        if (atLocation.size() != 1) {
            reasons.add("season " + entry.getSeasonId() + " has " + (atLocation.isEmpty() ? "no" : "several") + " company bases at location " + entry.getLocationId());
            return null;
        }
        return atLocation.getFirst();
    }

    private static Rules rulesOn(LocalDate day, List<NAUSYS_RestYachtCheckInPeriod> periods) {
        Set<Rules> found = new HashSet<>();
        for (NAUSYS_RestYachtCheckInPeriod period : periods) {
            if (period.getDateFrom() == null || period.getDateTo() == null) continue;
            if (day.isBefore(period.getDateFrom()) || day.isAfter(period.getDateTo())) continue;
            found.add(new Rules(
                    period.getCheckInTime(),
                    period.getCheckOutTime(),
                    Set.copyOf(period.getCheckInDays()),
                    Set.copyOf(period.getCheckOutDays()),
                    period.getMinimalReservationDuration() == null || period.getMinimalReservationDuration() < 1 ? null : period.getMinimalReservationDuration()
            ));
        }
        if (found.isEmpty()) return null;
        return found.size() == 1 ? found.iterator().next() : CONFLICTING;
    }

    private static SuppliedYacht.Schedule schedule(Group group, LocalDate firstNight, LocalDate lastNight) {
        Rules rules = group.rules();
        return new SuppliedYacht.Schedule(
                firstNight,
                lastNight.plusDays(1),
                group.place(),
                group.base().entity(),
                rules.checkInTime() != null ? rules.checkInTime() : group.base().checkInTime(),
                rules.checkOutTime() != null ? rules.checkOutTime() : group.base().checkOutTime(),
                rules.checkInDays(),
                rules.checkOutDays(),
                rules.minNights(),
                group.weekly()
        );
    }

    private static LocalDate latest(LocalDate... dates) {
        return Arrays.stream(dates).filter(Objects::nonNull).max(Comparator.naturalOrder()).orElseThrow();
    }
}
