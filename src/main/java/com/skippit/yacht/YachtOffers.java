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
import java.util.NavigableSet;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class YachtOffers {
    public static final int INDICATIVE_NIGHTS = 7;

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
                        eligible(yacht, trip, guests, verifiedLive ? Set.of() : freshness.staleVessels()),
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
        return listing.getSchedules().stream()
                .filter(period -> period.getValidTo() == null || period.getValidTo().isAfter(today))
                .filter(period -> tree.place(period.getDeparture().getId()).filter(tree::isOpenPoint).isPresent())
                .toList();
    }

    public List<PricedResults.Priced> priced(Collection<Long> points, Trip trip, Integer guests, Collection<Long> categories) {
        if (points.isEmpty() || trip != null && trip.startsBefore(today())) return List.of();
        QYacht yacht = QYacht.yacht;
        Expression<Long> amount = trip == null ? indicativeNight(yacht, points) : tripAmount(yacht, trip);
        SkippitSettings settings = skippitSettingsService.settings();
        return new JPAQuery<>(entityManager)
                .select(yacht.id, yacht.insertedAt, amount)
                .from(yacht)
                .where(searchable(yacht, points, trip, guests, categories))
                .fetch()
                .stream()
                .map(row -> {
                    Long base = row.get(amount);
                    long charged = base == null ? 0 : trip == null ? base * INDICATIVE_NIGHTS : base;
                    return new PricedResults.Priced(row.get(yacht.id), row.get(yacht.insertedAt), base == null ? null : Offer.of(Math.toIntExact(charged), settings));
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
        NavigableSet<LocalDate> free = new TreeSet<>(freeDays(listing.getId())).tailSet(today, true);
        List<YachtSchedule> schedules = listing.getSchedules().stream()
                .filter(period -> period.getDeparture().getId().equals(point.getId()))
                .toList();
        Availability availability = listing.getAvailability();
        List<LocalDate> arrivals = free.stream()
                .filter(day -> schedules.stream().anyMatch(period -> !returns(period, availability, free, day).isEmpty()))
                .toList();
        List<LocalDate> returns = arrival == null ? List.of() : schedules.stream()
                .flatMap(period -> returns(period, availability, free, arrival).stream())
                .distinct()
                .sorted()
                .toList();
        return new YachtCalendarResponse(arrivals, returns);
    }

    private static List<LocalDate> returns(YachtSchedule period, Availability availability, NavigableSet<LocalDate> free, LocalDate from) {
        if (period.getValidFrom() != null && period.getValidFrom().isAfter(from)) return List.of();
        if (!period.getCheckInDays().isEmpty() && !period.getCheckInDays().contains(from.getDayOfWeek())) return List.of();
        Integer maxDays = availability == null ? null : availability.getMaxDays();
        List<LocalDate> returns = new ArrayList<>();
        for (LocalDate night = from; free.contains(night); night = night.plusDays(1)) {
            LocalDate checkout = night.plusDays(1);
            long nights = ChronoUnit.DAYS.between(from, checkout);
            if (period.getValidTo() != null && checkout.isAfter(period.getValidTo()) || maxDays != null && nights > maxDays) break;
            if (allows(period, availability, nights, checkout)) returns.add(checkout);
        }
        return returns;
    }

    // the calendar's form of the duration and weekday rules departsWithin and eligible apply in the database: change both together
    private static boolean allows(YachtSchedule period, Availability availability, long nights, LocalDate checkout) {
        return (nights % 7 == 0 || !period.isWeeklyRates())
                && (period.getMinNights() == null || period.getMinNights() <= nights)
                && (availability == null || availability.getMinDays() == null || availability.getMinDays() <= nights)
                && (period.getCheckOutDays().isEmpty() || period.getCheckOutDays().contains(checkout.getDayOfWeek()));
    }

    private List<LocalDate> freeDays(Long yachtId) {
        Set<Long> stale = freshness.staleVessels();
        QYacht yacht = QYacht.yacht;
        QAvailabilityDate date = QAvailabilityDate.availabilityDate;
        QBooking booking = QBooking.booking;
        QVesselOccupancy occupancy = QVesselOccupancy.vesselOccupancy;
        return new JPAQuery<>(entityManager)
                .select(date.date)
                .from(date)
                .join(yacht).on(yacht.id.eq(date.availability.product.id))
                .where(
                        yacht.id.eq(yachtId),
                        sellable(yacht),
                        fresh(yacht, stale),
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

    public long countSearchable(Collection<Long> vesselIds, PlaceTree tree) {
        if (vesselIds.isEmpty()) return 0;
        QYacht yacht = QYacht.yacht;
        Long count = new JPAQuery<>(entityManager)
                .select(yacht.count())
                .from(yacht)
                .where(yacht.vessel.id.in(vesselIds), searchable(yacht, openPoints(tree), null, null, List.of()))
                .fetchOne();
        return count == null ? 0 : count;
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
                .and(trip == null ? sellable(yacht).and(fits(yacht, guests)) : eligible(yacht, trip, guests, freshness.staleVessels()));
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

    private static Expression<Long> indicativeNight(QYacht yacht, Collection<Long> points) {
        QAvailabilityDate night = new QAvailabilityDate("indicativeNight");
        QYachtSchedule schedule = new QYachtSchedule("indicativeSchedule");
        return JPAExpressions.select(AvailabilityDate.finalAmount(night).min())
                .from(night)
                .where(
                        night.availability.product.id.eq(yacht.id),
                        night.date.goe(today()),
                        JPAExpressions.selectOne().from(schedule).where(
                                schedule.yacht.id.eq(yacht.id),
                                schedule.departure.id.in(points),
                                schedule.validFrom.isNull().or(schedule.validFrom.loe(night.date)),
                                schedule.validTo.isNull().or(schedule.validTo.gt(night.date))
                        ).exists()
                );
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
