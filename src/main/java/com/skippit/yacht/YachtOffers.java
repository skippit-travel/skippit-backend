package com.skippit.yacht;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.skippit.availability.Availability;
import com.skippit.availability.AvailabilityDate;
import com.skippit.availability.QAvailability;
import com.skippit.availability.QAvailabilityDate;
import com.skippit.booking.BookStatus;
import com.skippit.booking.Offer;
import com.skippit.booking.QBooking;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.Status;
import com.skippit.common.Trip;
import com.skippit.location.Place;
import com.skippit.location.PlaceTree;
import com.skippit.search.PriceBasis;
import com.skippit.provider.AvailabilityFreshness;
import com.skippit.provider.QProviderConnection;
import com.skippit.search.PricedResults;
import com.skippit.settings.SkippitSettings;
import com.skippit.settings.SkippitSettingsService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class YachtOffers {
    public static final int WEEK = 7;
    private static final int INDICATIVE_BATCH = 100;

    @PersistenceContext
    private EntityManager entityManager;

    private final SkippitSettingsService skippitSettingsService;
    private final AvailabilityFreshness freshness;

    public YachtOffers(SkippitSettingsService skippitSettingsService, AvailabilityFreshness freshness) {
        this.skippitSettingsService = skippitSettingsService;
        this.freshness = freshness;
    }

    public record YachtOffer(Yacht yacht, YachtSchedule schedule, Offer offer, Trip trip) {}

    public List<YachtOffer> matches(Long yachtId, Collection<Long> points, Trip trip, Integer guests, boolean verifiedLive) {
        if (points.isEmpty() || trip.startsBefore(today())) return List.of();
        QYacht yacht = QYacht.yacht;
        QYachtSchedule schedule = QYachtSchedule.yachtSchedule;
        List<Tuple> found = new JPAQuery<>(entityManager)
                .select(yacht, schedule)
                .from(yacht)
                .join(schedule).on(schedule.yacht.id.eq(yacht.id))
                .where(
                        yacht.id.eq(yachtId),
                        eligible(yacht, trip, guests, verifiedLive ? Set.of() : freshness.staleVessels(trip)),
                        departsWithin(schedule, points, trip)
                )
                .orderBy(schedule.validFrom.asc().nullsFirst(), schedule.id.asc())
                .fetch();
        Map<Long, YachtOffer> byPoint = new LinkedHashMap<>();
        for (Tuple row : found) {
            Yacht listing = row.get(yacht);
            YachtSchedule period = row.get(schedule);
            byPoint.computeIfAbsent(period.getDeparture().getId(), point -> new YachtOffer(listing, period, offer(listing, trip), trip));
        }
        return List.copyOf(byPoint.values());
    }

    public Optional<YachtOffer> find(Long yachtId, Place point, Trip trip, Integer guests, boolean verifiedLive) {
        return matches(yachtId, List.of(point.getId()), trip, guests, verifiedLive).stream().findFirst();
    }

    public List<YachtSchedule> upcoming(Yacht listing, PlaceTree tree) {
        LocalDate today = today();
        List<YachtSchedule> open = listing.getSchedules().stream()
                .filter(period -> period.getValidTo() == null || period.getValidTo().isAfter(today))
                .filter(period -> tree.place(period.getDeparture().getId()).filter(tree::isOpenPoint).isPresent())
                .toList();
        if (open.isEmpty()) return open;
        List<Long> points = open.stream().map(period -> period.getDeparture().getId()).distinct().toList();
        NavigableMap<LocalDate, Integer> free = lastKnownFreeNights(List.of(listing.getId()), points).getOrDefault(listing.getId(), new TreeMap<>());
        Availability limits = listing.getAvailability();
        return open.stream()
                .filter(period -> stays(period, minDays(limits), maxDays(limits), free, today).shortest() != null)
                .toList();
    }

    public record Indicative(Long yachtId, LocalDateTime insertedAt, Offer offer, PriceBasis basis, Long stayNights, Offer stay, List<Long> points) {
        public PricedResults.Priced priced() {
            return new PricedResults.Priced(yachtId, insertedAt, offer);
        }
    }

    public List<Indicative> indicative(Collection<Long> points, Integer guests, Collection<Long> categories) {
        if (points.isEmpty()) return List.of();
        LocalDate today = today();
        QYacht yacht = QYacht.yacht;
        BooleanExpression candidates = searchable(yacht, points, null, guests, categories);
        Map<Long, LocalDateTime> insertedAt = new LinkedHashMap<>();
        Map<Long, Integer[]> limits = new LinkedHashMap<>();
        QAvailability availability = new QAvailability("indicativeLimits");
        for (Tuple row : new JPAQuery<>(entityManager)
                .select(yacht.id, yacht.insertedAt, availability.minDays, availability.maxDays)
                .from(yacht)
                .leftJoin(availability).on(availability.product.id.eq(yacht.id))
                .where(candidates)
                .fetch()) {
            insertedAt.put(row.get(yacht.id), row.get(yacht.insertedAt));
            limits.put(row.get(yacht.id), new Integer[]{row.get(availability.minDays), row.get(availability.maxDays)});
        }
        SkippitSettings settings = skippitSettingsService.settings();
        List<Long> ids = List.copyOf(insertedAt.keySet());
        List<Indicative> found = new ArrayList<>();
        for (int start = 0; start < ids.size(); start += INDICATIVE_BATCH) {
            List<Long> batch = ids.subList(start, Math.min(start + INDICATIVE_BATCH, ids.size()));
            Map<Long, List<YachtSchedule>> schedules = schedulesOf(batch, points);
            Map<Long, NavigableMap<LocalDate, Integer>> free = lastKnownFreeNights(batch, points);
            for (Long id : batch) {
                Integer[] limit = limits.get(id);
                Indicative priced = indicative(id, insertedAt.get(id), schedules.getOrDefault(id, List.of()), limit[0], limit[1],
                        free.getOrDefault(id, new TreeMap<>()), today, settings);
                if (priced != null) found.add(priced);
            }
        }
        return found;
    }

    private Map<Long, List<YachtSchedule>> schedulesOf(Collection<Long> yachtIds, Collection<Long> points) {
        QYachtSchedule schedule = new QYachtSchedule("indicativeSchedule");
        return new JPAQuery<>(entityManager)
                .select(schedule)
                .from(schedule)
                .where(schedule.yacht.id.in(yachtIds), departsWithin(schedule, points, null))
                .orderBy(schedule.validFrom.asc().nullsFirst(), schedule.id.asc())
                .fetch()
                .stream()
                .collect(Collectors.groupingBy(period -> period.getYacht().getId(), LinkedHashMap::new, Collectors.toList()));
    }

    private static Indicative indicative(Long id, LocalDateTime insertedAt, List<YachtSchedule> schedules, Integer minDays, Integer maxDays,
                                         NavigableMap<LocalDate, Integer> nights, LocalDate today, SkippitSettings settings) {
        Stay week = null;
        Stay shortest = null;
        List<Long> feasible = new ArrayList<>();
        for (YachtSchedule period : schedules) {
            Stays stays = stays(period, minDays, maxDays, nights, today);
            if (stays.shortest() == null) continue;
            if (!feasible.contains(period.getDeparture().getId())) feasible.add(period.getDeparture().getId());
            if (stays.week() != null && (week == null || stays.week().amount() < week.amount())) week = stays.week();
            if (shortest == null || stays.shortest().isShorterOrCheaperThan(shortest)) shortest = stays.shortest();
        }
        if (feasible.isEmpty()) return null;
        if (week != null) return new Indicative(id, insertedAt, Offer.of(week.amount(), settings), PriceBasis.FROM_PER_WEEK, null, null, feasible);
        int weekly = Math.toIntExact(Math.round((double) shortest.amount() * WEEK / shortest.nights()));
        return new Indicative(id, insertedAt, Offer.of(weekly, settings), PriceBasis.FROM_PER_WEEK_EQUIVALENT, shortest.nights(), Offer.of(shortest.amount(), settings), feasible);
    }

    private record Stay(long nights, int amount) {
        boolean isShorterOrCheaperThan(Stay other) {
            return nights < other.nights || nights == other.nights && amount < other.amount;
        }
    }

    private record Stays(Stay week, Stay shortest) {}

    private static Stays stays(YachtSchedule period, Integer minDays, Integer maxDays, NavigableMap<LocalDate, Integer> free, LocalDate today) {
        LocalDate first = period.getValidFrom() == null || period.getValidFrom().isBefore(today) ? today : period.getValidFrom();
        long longestNeeded = Math.max(WEEK, Math.max(period.getMinNights() == null ? 0 : period.getMinNights(), minDays == null ? 0 : minDays)) + WEEK;
        Stay week = null;
        Stay shortest = null;
        for (LocalDate arrival : free.tailMap(first, true).keySet()) {
            if (period.getValidTo() != null && !arrival.isBefore(period.getValidTo())) break;
            if (!period.getCheckInDays().isEmpty() && !period.getCheckInDays().contains(arrival.getDayOfWeek())) continue;
            int amount = 0;
            boolean found = false;
            for (LocalDate night = arrival; free.containsKey(night); night = night.plusDays(1)) {
                amount += free.get(night);
                LocalDate checkout = night.plusDays(1);
                long nights = ChronoUnit.DAYS.between(arrival, checkout);
                if (nights > longestNeeded || period.getValidTo() != null && checkout.isAfter(period.getValidTo()) || maxDays != null && nights > maxDays) break;
                if (!allows(period, minDays, nights, checkout)) continue;
                Stay stay = new Stay(nights, amount);
                if (nights == WEEK && (week == null || amount < week.amount())) week = stay;
                if (!found && (shortest == null || stay.isShorterOrCheaperThan(shortest))) shortest = stay;
                found = true;
                if (nights >= WEEK) break;
            }
        }
        return new Stays(week, shortest);
    }

    public List<PricedResults.Priced> priced(Collection<Long> points, Trip trip, Integer guests, Collection<Long> categories) {
        if (points.isEmpty() || trip.startsBefore(today())) return List.of();
        QYacht yacht = QYacht.yacht;
        Expression<Long> amount = tripAmount(yacht, trip);
        SkippitSettings settings = skippitSettingsService.settings();
        return new JPAQuery<>(entityManager)
                .select(yacht.id, yacht.insertedAt, amount)
                .from(yacht)
                .where(searchable(yacht, points, trip, guests, categories))
                .fetch()
                .stream()
                .map(row -> {
                    Long base = row.get(amount);
                    return new PricedResults.Priced(row.get(yacht.id), row.get(yacht.insertedAt), base == null ? null : Offer.of(Math.toIntExact(base), settings));
                })
                .toList();
    }

    public Map<Long, List<Place>> departures(Collection<Long> yachtIds, Collection<Long> points, Trip trip) {
        if (yachtIds.isEmpty()) return Map.of();
        QYachtSchedule schedule = QYachtSchedule.yachtSchedule;
        return new JPAQuery<>(entityManager)
                .select(schedule)
                .from(schedule)
                .where(schedule.yacht.id.in(yachtIds), departsWithin(schedule, points, trip))
                .orderBy(schedule.validFrom.asc().nullsFirst(), schedule.id.asc())
                .fetch()
                .stream()
                .collect(Collectors.groupingBy(period -> period.getYacht().getId(), LinkedHashMap::new,
                        Collectors.mapping(YachtSchedule::getDeparture, Collectors.collectingAndThen(Collectors.toList(), places -> places.stream().distinct().toList()))));
    }

    public Offer offer(Yacht listing, Trip trip) {
        if (listing.getAvailability() == null || listing.getAvailability().getDates().isEmpty()) return null;
        return Offer.of(listing.getAvailability().getDates().stream()
                .filter(date -> !date.getDate().isBefore(trip.from()) && date.getDate().isBefore(trip.checkout()))
                .mapToInt(AvailabilityDate::finalAmount)
                .sum(), skippitSettingsService.settings());
    }

    public YachtCalendarResponse calendar(Yacht listing, Place point, LocalDate arrival) {
        LocalDate today = today();
        NavigableSet<LocalDate> free = new TreeSet<>(freeDays(listing)).tailSet(today, true);
        List<YachtSchedule> schedules = listing.getSchedules().stream()
                .filter(period -> period.getDeparture().getId().equals(point.getId()))
                .toList();
        Integer minDays = minDays(listing.getAvailability());
        Integer maxDays = maxDays(listing.getAvailability());
        List<LocalDate> arrivals = free.stream()
                .filter(day -> schedules.stream().anyMatch(period -> !returns(period, minDays, maxDays, free, day).isEmpty()))
                .toList();
        List<LocalDate> returns = arrival == null ? List.of() : schedules.stream()
                .flatMap(period -> returns(period, minDays, maxDays, free, arrival).stream())
                .distinct()
                .sorted()
                .toList();
        return new YachtCalendarResponse(arrivals, returns);
    }

    private static List<LocalDate> returns(YachtSchedule period, Integer minDays, Integer maxDays, NavigableSet<LocalDate> free, LocalDate from) {
        if (period.getValidFrom() != null && period.getValidFrom().isAfter(from)) return List.of();
        if (!period.getCheckInDays().isEmpty() && !period.getCheckInDays().contains(from.getDayOfWeek())) return List.of();
        List<LocalDate> returns = new ArrayList<>();
        for (LocalDate night = from; free.contains(night); night = night.plusDays(1)) {
            LocalDate checkout = night.plusDays(1);
            long nights = ChronoUnit.DAYS.between(from, checkout);
            if (period.getValidTo() != null && checkout.isAfter(period.getValidTo()) || maxDays != null && nights > maxDays) break;
            if (allows(period, minDays, nights, checkout)) returns.add(checkout);
        }
        return returns;
    }

    // the calendar's form of the duration and weekday rules departsWithin and eligible apply in the database: change both together
    private static boolean allows(YachtSchedule period, Integer minDays, long nights, LocalDate checkout) {
        return (nights % WEEK == 0 || !period.isWeeklyRates())
                && (period.getMinNights() == null || period.getMinNights() <= nights)
                && (minDays == null || minDays <= nights)
                && (period.getCheckOutDays().isEmpty() || period.getCheckOutDays().contains(checkout.getDayOfWeek()));
    }

    private static Integer minDays(Availability availability) {
        return availability == null ? null : availability.getMinDays();
    }

    private static Integer maxDays(Availability availability) {
        return availability == null ? null : availability.getMaxDays();
    }

    private Map<Long, NavigableMap<LocalDate, Integer>> lastKnownFreeNights(Collection<Long> yachtIds, Collection<Long> points) {
        QYacht yacht = QYacht.yacht;
        QAvailabilityDate date = new QAvailabilityDate("freeNight");
        QYachtSchedule schedule = new QYachtSchedule("freeNightSchedule");
        QBooking booking = new QBooking("freeNightBooking");
        QVesselOccupancy occupancy = new QVesselOccupancy("freeNightOccupancy");
        Expression<Long> amount = AvailabilityDate.finalAmount(date);
        Map<Long, NavigableMap<LocalDate, Integer>> free = new LinkedHashMap<>();
        new JPAQuery<>(entityManager)
                .select(yacht.id, date.date, amount)
                .from(date)
                .join(yacht).on(yacht.id.eq(date.availability.product.id))
                .where(
                        yacht.id.in(yachtIds),
                        date.date.goe(today()),
                        JPAExpressions.selectOne().from(schedule).where(
                                schedule.yacht.id.eq(yacht.id),
                                schedule.departure.id.in(points),
                                schedule.validFrom.isNull().or(schedule.validFrom.loe(date.date)),
                                schedule.validTo.isNull().or(schedule.validTo.gt(date.date))
                        ).exists(),
                        JPAExpressions.selectOne().from(booking).where(
                                booking.vessel.id.eq(yacht.vessel.id),
                                booking.status.eq(Status.ACTIVE),
                                booking.bookStatus.in(BookStatus.APPROVAL_PENDING, BookStatus.APPROVED),
                                booking.from.loe(date.date),
                                booking.to.gt(date.date)
                        ).notExists(),
                        JPAExpressions.selectOne().from(occupancy).where(
                                occupancy.vessel.id.eq(yacht.vessel.id),
                                occupancy.from.loe(date.date),
                                occupancy.to.gt(date.date),
                                blocking(occupancy)
                        ).notExists()
                )
                .fetch()
                .forEach(row -> free.computeIfAbsent(row.get(yacht.id), id -> new TreeMap<>())
                        .put(row.get(date.date), Math.toIntExact(row.get(amount))));
        return free;
    }

    private List<LocalDate> freeDays(Yacht listing) {
        Set<Integer> stale = freshness.staleYears(listing.getVessel().getId());
        QYacht yacht = QYacht.yacht;
        QAvailabilityDate date = QAvailabilityDate.availabilityDate;
        QBooking booking = QBooking.booking;
        QVesselOccupancy occupancy = QVesselOccupancy.vesselOccupancy;
        return new JPAQuery<>(entityManager)
                .select(date.date)
                .from(date)
                .join(yacht).on(yacht.id.eq(date.availability.product.id))
                .where(
                        yacht.id.eq(listing.getId()),
                        sellable(yacht),
                        stale.isEmpty() ? null : date.date.year().notIn(stale),
                        JPAExpressions.selectOne().from(booking).where(
                                booking.vessel.id.eq(yacht.vessel.id),
                                booking.status.eq(Status.ACTIVE),
                                booking.bookStatus.in(BookStatus.APPROVAL_PENDING, BookStatus.APPROVED),
                                booking.from.loe(date.date),
                                booking.to.gt(date.date)
                        ).notExists(),
                        JPAExpressions.selectOne().from(occupancy).where(
                                occupancy.vessel.id.eq(yacht.vessel.id),
                                occupancy.from.loe(date.date),
                                occupancy.to.gt(date.date),
                                blocking(occupancy)
                        ).notExists()
                )
                .orderBy(date.date.asc())
                .fetch();
    }

    public Set<Long> searchableVessels(Collection<Long> vesselIds, PlaceTree tree) {
        if (vesselIds.isEmpty()) return Set.of();
        QYacht yacht = QYacht.yacht;
        return new JPAQuery<>(entityManager)
                .select(yacht.vessel.id)
                .from(yacht)
                .where(yacht.vessel.id.in(vesselIds), searchable(yacht, openPoints(tree), null, null, List.of()))
                .fetch().stream().collect(Collectors.toSet());
    }

    public static List<Long> openPoints(PlaceTree tree) {
        return tree.openPointsWithin(null).stream().map(Place::getId).toList();
    }

    private static LocalDate today() {
        return DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
    }

    private BooleanExpression searchable(QYacht yacht, Collection<Long> points, Trip trip, Integer guests, Collection<Long> categories) {
        QYachtSchedule schedule = new QYachtSchedule("searchedSchedule");
        BooleanExpression searchable = JPAExpressions.selectOne().from(schedule)
                .where(schedule.yacht.id.eq(yacht.id), departsWithin(schedule, points, trip))
                .exists()
                .and(trip == null ? sellable(yacht).and(fits(yacht, guests)) : eligible(yacht, trip, guests, freshness.staleVessels(trip)));
        if (categories.isEmpty()) {
            return searchable;
        }
        QYachtModel model = new QYachtModel("searchedModel");
        return searchable.and(JPAExpressions.selectOne().from(model)
                .where(model.id.eq(yacht.vessel.model.id), model.category.id.in(categories))
                .exists());
    }

    private static Expression<Long> tripAmount(QYacht yacht, Trip trip) {
        QAvailabilityDate night = new QAvailabilityDate("tripNight");
        return JPAExpressions.select(AvailabilityDate.finalAmount(night).sum())
                .from(night)
                .where(night.availability.product.id.eq(yacht.id), night.date.goe(trip.from()), night.date.lt(trip.checkout()));
    }

    private static BooleanExpression sellable(QYacht yacht) {
        QProviderConnection connection = new QProviderConnection("bookingSource");
        return yacht.status.eq(Status.ACTIVE)
                .and(yacht.current.isTrue())
                .and(yacht.paused.isNull())
                .and(yacht.review.isNull())
                .and(yacht.bookingConnection.isNull().or(JPAExpressions.selectOne().from(connection).where(
                        connection.id.eq(yacht.bookingConnection.id),
                        connection.status.eq(Status.ACTIVE),
                        connection.canBook.isTrue()
                ).exists()));
    }

    private static BooleanExpression fits(QYacht yacht, Integer guests) {
        return guests == null ? yacht.id.isNotNull() : yacht.maxPersons.isNull().or(yacht.maxPersons.goe(guests));
    }

    private static BooleanExpression fresh(QYacht yacht, Set<Long> stale) {
        return stale.isEmpty() ? yacht.id.isNotNull() : yacht.vessel.id.notIn(stale);
    }

    private static BooleanExpression blocking(QVesselOccupancy occupancy) {
        return occupancy.optionExpiresAt.isNull().or(occupancy.optionExpiresAt.after(LocalDateTime.now()));
    }

    private static BooleanExpression eligible(QYacht yacht, Trip trip, Integer guests, Set<Long> stale) {
        QAvailability availability = new QAvailability("tripAvailability");
        QAvailabilityDate priced = new QAvailabilityDate("pricedNight");
        QBooking booking = new QBooking("vesselBooking");
        QVesselOccupancy occupancy = new QVesselOccupancy("vesselOccupancy");
        long nights = trip.nights();
        return sellable(yacht)
                .and(fresh(yacht, stale))
                .and(fits(yacht, guests))
                .and(JPAExpressions.select(priced.date.countDistinct()).from(priced).where(
                        priced.availability.product.id.eq(yacht.id),
                        priced.date.goe(trip.from()),
                        priced.date.lt(trip.checkout())
                ).eq(nights))
                .and(JPAExpressions.selectOne().from(availability).where(
                        availability.product.id.eq(yacht.id),
                        availability.minDays.gt(nights).or(availability.maxDays.lt(nights))
                ).notExists())
                .and(JPAExpressions.selectOne().from(booking).where(
                        booking.vessel.id.eq(yacht.vessel.id),
                        booking.status.eq(Status.ACTIVE),
                        booking.bookStatus.in(BookStatus.APPROVAL_PENDING, BookStatus.APPROVED),
                        booking.from.lt(trip.checkout()),
                        booking.to.gt(trip.from())
                ).notExists())
                .and(JPAExpressions.selectOne().from(occupancy).where(
                        occupancy.vessel.id.eq(yacht.vessel.id),
                        occupancy.from.lt(trip.checkout()),
                        occupancy.to.gt(trip.from()),
                        blocking(occupancy)
                ).notExists());
    }

    private static BooleanExpression departsWithin(QYachtSchedule schedule, Collection<Long> points, Trip trip) {
        BooleanExpression departs = schedule.departure.id.in(points);
        if (trip == null) {
            return departs.and(schedule.validTo.isNull().or(schedule.validTo.gt(today())));
        }
        long nights = trip.nights();
        BooleanExpression rateUnit = nights % 7 == 0 ? schedule.id.isNotNull() : schedule.weeklyRates.isFalse();
        return departs
                .and(rateUnit)
                .and(schedule.minNights.isNull().or(schedule.minNights.loe((int) nights)))
                .and(schedule.validFrom.isNull().or(schedule.validFrom.loe(trip.from())))
                .and(schedule.validTo.isNull().or(schedule.validTo.goe(trip.checkout())))
                .and(schedule.checkInDays.isEmpty().or(schedule.checkInDays.contains(trip.from().getDayOfWeek())))
                .and(schedule.checkOutDays.isEmpty().or(schedule.checkOutDays.contains(trip.checkout().getDayOfWeek())));
    }
}
