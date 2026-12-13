package com.skippit.yacht;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.skippit.availability.AvailabilityDate;
import com.skippit.availability.QAvailability;
import com.skippit.availability.QAvailabilityDate;
import com.skippit.booking.BookStatus;
import com.skippit.booking.Offer;
import com.skippit.booking.QBooking;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.Status;
import com.skippit.location.Place;
import com.skippit.location.PlaceTree;
import com.skippit.provider.AvailabilityFreshness;
import com.skippit.provider.QProviderConnection;
import com.skippit.search.SearchProductPredicates;
import com.skippit.settings.SkippitSettings;
import com.skippit.settings.SkippitSettingsService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class YachtOffers {
    @PersistenceContext
    private EntityManager entityManager;

    private final SkippitSettingsService skippitSettingsService;
    private final AvailabilityFreshness freshness;

    public YachtOffers(SkippitSettingsService skippitSettingsService, AvailabilityFreshness freshness) {
        this.skippitSettingsService = skippitSettingsService;
        this.freshness = freshness;
    }

    public record Trip(LocalDate from, LocalDate checkout) {
        // the database's timestamp columns hold a day more on each side: time zones shift the first, a same-day checkout reaches the last
        private static final LocalDate FIRST_STORED_DAY = LocalDate.of(-4712, 1, 2);
        private static final LocalDate LAST_STORED_DAY = LocalDate.of(294276, 12, 30);

        public static Optional<Trip> of(LocalDate from, LocalDate to) {
            if (from == null || to == null || from.isAfter(to) || from.isBefore(FIRST_STORED_DAY) || to.isAfter(LAST_STORED_DAY)) return Optional.empty();
            return Optional.of(new Trip(from, from.equals(to) ? to.plusDays(1) : to));
        }

        public long nights() {
            return ChronoUnit.DAYS.between(from, checkout);
        }
    }

    public record YachtOffer(Yacht yacht, YachtSchedule schedule, Offer offer, Trip trip) {}

    public Optional<YachtOffer> find(Long yachtId, LocalDate from, LocalDate to, Integer guests, PlaceTree tree) {
        return find(yachtId, from, to, guests, tree, false);
    }

    public Optional<YachtOffer> find(Long yachtId, LocalDate from, LocalDate to, Integer guests, PlaceTree tree, boolean verifiedLive) {
        Optional<Trip> requested = Trip.of(from, to);
        List<Long> points = openPoints(tree);
        if (requested.isEmpty() || points.isEmpty()) return Optional.empty();
        Trip trip = requested.get();
        QYacht yacht = QYacht.yacht;
        QYachtSchedule schedule = QYachtSchedule.yachtSchedule;
        Tuple found = new JPAQuery<>(entityManager)
                .select(yacht, schedule)
                .from(yacht)
                .join(schedule).on(schedule.yacht.id.eq(yacht.id))
                .where(
                        yacht.id.eq(yachtId),
                        eligible(yacht, trip, guests, null, null, verifiedLive ? Set.of() : freshness.staleVessels()),
                        departs(schedule, yacht, points, trip)
                )
                .fetchFirst();
        if (found == null) return Optional.empty();
        Yacht listing = found.get(yacht);
        return Optional.of(new YachtOffer(listing, found.get(schedule), offer(listing, trip), trip));
    }

    public Optional<YachtSchedule> nextDeparture(Yacht listing, PlaceTree tree) {
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        return listing.getSchedules().stream()
                .filter(period -> period.getValidTo() == null || period.getValidTo().isAfter(today))
                .filter(period -> tree.place(period.getDeparture().getId()).filter(tree::isOpenPoint).isPresent())
                .findFirst();
    }

    public BooleanExpression searchable(QYacht yacht, Collection<Long> points, Trip trip, Integer priceFrom, Integer priceTo) {
        QYachtSchedule schedule = new QYachtSchedule("searchedSchedule");
        BooleanExpression departs = JPAExpressions.selectOne().from(schedule).where(departs(schedule, yacht, points, trip)).exists();
        if (trip == null) {
            LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
            return sellable(yacht).and(departs).and(SearchProductPredicates.isAvailableFrom(yacht._super, today, priceFrom, priceTo));
        }
        return eligible(yacht, trip, null, priceFrom, priceTo, freshness.staleVessels()).and(departs);
    }

    public Offer offer(Yacht listing, Trip trip) {
        SkippitSettings settings = skippitSettingsService.settings();
        List<AvailabilityDate> dates = listing.getAvailability() == null ? List.of() : listing.getAvailability().getDates();
        if (dates.isEmpty()) return null;
        return Offer.of(dates.stream()
                .filter(date -> !date.getDate().isBefore(trip.from()) && date.getDate().isBefore(trip.checkout()))
                .mapToInt(AvailabilityDate::finalAmount)
                .sum(), settings);
    }

    public List<LocalDate> freeDays(Long yachtId) {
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
                .where(yacht.vessel.id.in(vesselIds), searchable(yacht, openPoints(tree), null, null, null))
                .fetchOne();
        return count == null ? 0 : count;
    }

    public static List<Long> openPoints(PlaceTree tree) {
        return tree.openPointsWithin(null).stream().map(Place::getId).toList();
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
                        connection.canBook.isTrue(),
                        connection.failure.isNull()
                ).exists()));
    }

    private static BooleanExpression fresh(QYacht yacht, Set<Long> stale) {
        return stale.isEmpty() ? yacht.id.isNotNull() : yacht.vessel.id.notIn(stale);
    }

    private static BooleanExpression blocking(QVesselOccupancy occupancy) {
        return occupancy.optionExpiresAt.isNull().or(occupancy.optionExpiresAt.after(LocalDateTime.now()));
    }

    private static BooleanExpression eligible(QYacht yacht, Trip trip, Integer guests, Integer priceFrom, Integer priceTo, Set<Long> stale) {
        QAvailability availability = new QAvailability("tripAvailability");
        QAvailabilityDate priced = new QAvailabilityDate("pricedNight");
        QBooking booking = new QBooking("vesselBooking");
        QVesselOccupancy occupancy = new QVesselOccupancy("vesselOccupancy");
        long nights = trip.nights();
        BooleanExpression priceInRange = AvailabilityDate.finalAmount(priced).goe(Objects.requireNonNullElse(priceFrom, 0));
        if (priceTo != null) {
            priceInRange = priceInRange.and(AvailabilityDate.finalAmount(priced).loe(priceTo));
        }
        BooleanExpression eligible = sellable(yacht)
                .and(fresh(yacht, stale))
                .and(JPAExpressions.select(priced.date.countDistinct()).from(priced).where(
                        priced.availability.product.id.eq(yacht.id),
                        priced.date.goe(trip.from()),
                        priced.date.lt(trip.checkout()),
                        priceInRange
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
        return guests == null ? eligible : eligible.and(yacht.maxPersons.isNull().or(yacht.maxPersons.goe(guests)));
    }

    private static BooleanExpression departs(QYachtSchedule schedule, QYacht yacht, Collection<Long> points, Trip trip) {
        BooleanExpression departs = schedule.yacht.id.eq(yacht.id).and(schedule.departure.id.in(points));
        if (trip == null) {
            LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
            return departs.and(schedule.validTo.isNull().or(schedule.validTo.gt(today)));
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
