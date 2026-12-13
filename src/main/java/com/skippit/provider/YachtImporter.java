package com.skippit.provider;

import com.skippit.availability.Availability;
import com.skippit.availability.AvailabilityDate;
import com.skippit.availability.AvailabilityService;
import com.skippit.availability.TransformAvailability;
import com.skippit.common.Status;
import com.skippit.yacht.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class YachtImporter {
    public static final String CURRENCY = "EUR";
    private static final String TIME_ZONE = "Europe/Athens";

    @PersistenceContext
    private EntityManager entityManager;

    private final ExternalRefRepository refs;
    private final VesselRepository vessels;
    private final YachtRepository yachts;
    private final OperatorRepository operators;
    private final YachtScheduleRepository schedules;
    private final ImportRunRepository runs;
    private final AvailabilityService availabilityService;
    private final ProviderGrantRepository grants;
    private final BookingSourceSwitchRepository switches;

    public YachtImporter(
            ExternalRefRepository refs,
            VesselRepository vessels,
            YachtRepository yachts,
            OperatorRepository operators,
            YachtScheduleRepository schedules,
            ImportRunRepository runs,
            AvailabilityService availabilityService,
            ProviderGrantRepository grants,
            BookingSourceSwitchRepository switches
    ) {
        this.refs = refs;
        this.vessels = vessels;
        this.yachts = yachts;
        this.operators = operators;
        this.schedules = schedules;
        this.runs = runs;
        this.availabilityService = availabilityService;
        this.grants = grants;
        this.switches = switches;
    }

    public ImportRun apply(ProviderConnection connection, ImportRequest request, String scope, List<SuppliedYacht> supplied, boolean complete) {
        ImportRun run = ImportRun.builder()
                .status(Status.ACTIVE)
                .connection(connection)
                .mode(request.mode())
                .kind(ImportScopeKind.FLEET)
                .trigger(request.trigger())
                .outcome(ImportOutcome.COMPLETE)
                .finishedAt(LocalDateTime.now())
                .scope(scope)
                .received(supplied.size())
                .build();
        Set<Long> seen = new HashSet<>();
        for (SuppliedYacht yacht : supplied) {
            Optional<ExternalRef> known = refs.findByConnectionIdAndKindAndScopeAndExternalKey(connection.getId(), ExternalRefKind.VESSEL, scope, yacht.key());
            boolean reservedForOwner = !request.byOwner() && !grants.findGrantedFor(connection.getId(), scope, yacht.key()).isEmpty();
            if (known.isEmpty() && (reservedForOwner || yacht.schedules().isEmpty() && !request.byOwner())) {
                run.setSkipped(run.getSkipped() + 1);
                continue;
            }
            if (known.isEmpty()) {
                Yacht created = create(connection, request, scope, yacht);
                seen.add(created.getVessel().getId());
                run.setCreated(run.getCreated() + 1);
                if (created.getReview() != null) {
                    run.setHeld(run.getHeld() + 1);
                }
                continue;
            }
            seen.add(known.get().getVessel().getId());
            Optional<Yacht> listing = yachts.findByVesselIdAndCurrentTrue(known.get().getVessel().getId())
                    .filter(found -> request.mode() == ImportMode.SYNC && found.isSuppliedBy(connection) && found.getPaused() != ListingPause.ACCESS_LOST);
            if (listing.isEmpty()) {
                run.setSkipped(run.getSkipped() + 1);
                continue;
            }
            update(connection, listing.get(), yacht);
            run.setUpdated(run.getUpdated() + 1);
        }
        if (complete && request.mode() == ImportMode.SYNC) {
            run.setWithdrawn(withdrawMissing(connection, scope, seen));
        }
        return runs.save(run);
    }

    private Yacht create(ProviderConnection connection, ImportRequest request, String scope, SuppliedYacht supplied) {
        SuppliedYacht.Specs specs = supplied.specs();
        boolean duplicate = specs.model() != null && vessels.existsByNameAndModel(specs.name(), specs.model());
        Vessel vessel = Vessel.builder().status(Status.ACTIVE).build();
        applySpecs(vessel, specs);
        vessel = vessels.save(vessel);
        refs.save(ExternalRef.builder()
                .status(Status.ACTIVE)
                .connection(connection)
                .kind(ExternalRefKind.VESSEL)
                .scope(scope)
                .externalKey(supplied.key())
                .vessel(vessel)
                .build());

        ProviderConnection source = request.mode() == ImportMode.SYNC ? connection : null;
        ProviderConnection bookingSource = request.calendar() ? source : null;
        boolean reconcile = request.byOwner() && bookingSource == null;
        Yacht listing = Yacht.builder()
                .status(request.mode() == ImportMode.SYNC && !duplicate && !request.byOwner() ? Status.ACTIVE : Status.DRAFT)
                .user(request.owner())
                .vessel(vessel)
                .current(true)
                .manager(request.manager())
                .charterType(Objects.requireNonNullElse(supplied.charterType(), CharterType.BAREBOAT))
                .maxPersons(supplied.maxPersons())
                .operator(operator(connection, supplied.operator()))
                .specsConnection(source)
                .presentationConnection(request.presentation() ? source : null)
                .bookingConnection(bookingSource)
                .bookingSourceVersion(1)
                .termsVersion(1)
                .paused(reconcile ? ListingPause.SOURCE_SWITCH : null)
                .review(duplicate ? ListingReview.SUSPECTED_DUPLICATE : null)
                .build();
        if (request.presentation()) {
            applyPresentation(listing, supplied);
        }
        listing = yachts.save(listing);
        if (request.calendar()) {
            applyCalendar(listing, supplied);
        }
        else {
            availabilityService.save(TransformAvailability.get(null, listing));
        }
        if (reconcile) {
            switches.save(BookingSourceSwitch.builder().yacht(listing).from(connection).version(1).switchedAt(LocalDateTime.now()).build());
        }
        return listing;
    }

    private void update(ProviderConnection connection, Yacht listing, SuppliedYacht supplied) {
        if (isSource(listing.getSpecsConnection(), connection)) {
            applySpecs(listing.getVessel(), supplied.specs());
            listing.setMaxPersons(supplied.maxPersons());
        }
        if (isSource(listing.getPresentationConnection(), connection)) {
            applyPresentation(listing, supplied);
        }
        if (isSource(listing.getBookingConnection(), connection)) {
            listing.setOperator(operator(connection, supplied.operator()));
            if (supplied.charterType() != null && supplied.charterType() != listing.getCharterType()) {
                listing.setCharterType(supplied.charterType());
                listing.setTermsVersion(listing.getTermsVersion() + 1);
            }
            applyCalendar(listing, supplied);
            if (listing.getPaused() == ListingPause.WITHDRAWN_BY_SOURCE) {
                listing.setPaused(null);
            }
        }
    }

    private int withdrawMissing(ProviderConnection connection, String scope, Set<Long> seen) {
        int withdrawn = 0;
        for (ExternalRef ref : refs.findAllByConnectionIdAndKindAndScope(connection.getId(), ExternalRefKind.VESSEL, scope)) {
            if (seen.contains(ref.getVessel().getId())) continue;
            Optional<Yacht> listing = yachts.findByVesselIdAndCurrentTrue(ref.getVessel().getId())
                    .filter(found -> isSource(found.getBookingConnection(), connection) && found.getPaused() == null);
            if (listing.isPresent()) {
                listing.get().setPaused(ListingPause.WITHDRAWN_BY_SOURCE);
                withdrawn++;
            }
        }
        return withdrawn;
    }

    private static boolean isSource(ProviderConnection source, ProviderConnection connection) {
        return source != null && source.getId().equals(connection.getId());
    }

    private static void applySpecs(Vessel vessel, SuppliedYacht.Specs specs) {
        vessel.setName(specs.name());
        vessel.setModel(specs.model());
        vessel.setSailType(specs.sailType());
        vessel.setSteeringType(specs.steeringType());
        vessel.setDraught(specs.draught());
        vessel.setEnginePower(specs.enginePower());
        vessel.setGenoaTypeId(specs.genoaTypeId());
        vessel.setFuelTank(specs.fuelTank());
        vessel.setWaterTank(specs.waterTank());
        vessel.setWc(specs.wc());
        vessel.setCabins(specs.cabins());
        vessel.setBerths(specs.berths());
        vessel.getEquipment().clear();
        vessel.getEquipment().addAll(specs.equipment());
    }

    private static void applyPresentation(Yacht listing, SuppliedYacht supplied) {
        listing.setMainImage(supplied.mainPhoto());
        listing.setImages(new ArrayList<>(supplied.photos()));
    }

    public Operator operator(ProviderConnection connection, SuppliedYacht.Operator supplied) {
        if (supplied == null) return null;
        Optional<ExternalRef> known = refs.findByConnectionIdAndKindAndScopeAndExternalKey(connection.getId(), ExternalRefKind.OPERATOR, "", supplied.key());
        Operator operator = known.map(ExternalRef::getOperator).orElseGet(() -> Operator.builder().status(Status.ACTIVE).build());
        operator.setName(supplied.name());
        operator.setPhone(supplied.phone());
        operator.setEmail(supplied.email());
        operator = operators.save(operator);
        if (known.isEmpty()) {
            refs.save(ExternalRef.builder()
                    .status(Status.ACTIVE)
                    .connection(connection)
                    .kind(ExternalRefKind.OPERATOR)
                    .scope("")
                    .externalKey(supplied.key())
                    .operator(operator)
                    .build());
        }
        return operator;
    }

    private void applyCalendar(Yacht listing, SuppliedYacht supplied) {
        applySchedule(listing, supplied.schedules());
        Availability availability = availabilityService.findByProductId(listing.getId())
                .orElseGet(() -> availabilityService.save(TransformAvailability.get(null, listing)));
        availability.setRequireApproval(Objects.requireNonNullElse(supplied.requireApproval(), Boolean.TRUE));
        availability.setMinDays(supplied.minDays());
        availability.setMaxDays(supplied.maxDays());

        Map<LocalDate, Integer> rates = supplied.rates().stream()
                .filter(rate -> CURRENCY.equals(rate.currency()))
                .collect(Collectors.toMap(SuppliedYacht.Rate::date, SuppliedYacht.Rate::amount, (earlier, later) -> later));
        Map<LocalDate, AvailabilityDate> stored = availability.getDates().stream()
                .collect(Collectors.toMap(AvailabilityDate::getDate, Function.identity(), (kept, duplicate) -> kept));
        availabilityService.deleteDates(availability.getDates().stream()
                .filter(date -> !rates.containsKey(date.getDate()) || stored.get(date.getDate()) != date)
                .map(AvailabilityDate::getId)
                .toList());
        availabilityService.saveDates(rates.entrySet().stream()
                .map(rate -> {
                    AvailabilityDate date = Optional.ofNullable(stored.get(rate.getKey()))
                            .orElseGet(() -> AvailabilityDate.builder().availability(availability).date(rate.getKey()).build());
                    date.setAmount(rate.getValue());
                    date.setDiscount(0);
                    return date;
                })
                .toList());
    }

    private void applySchedule(Yacht listing, List<SuppliedYacht.Schedule> supplied) {
        List<YachtSchedule> periods = listing.getSchedules();
        if (periods.stream().map(YachtImporter::shapeOf).toList().equals(supplied)) return;
        schedules.deleteAll(periods);
        periods.clear();
        entityManager.flush();
        for (SuppliedYacht.Schedule each : supplied) {
            YachtSchedule period = YachtSchedule.builder()
                    .status(Status.ACTIVE)
                    .yacht(listing)
                    .timeZone(TIME_ZONE)
                    .validFrom(each.validFrom())
                    .validTo(each.validTo())
                    .departure(each.departure())
                    .returnPoint(each.departure())
                    .base(each.base())
                    .checkInTime(each.checkInTime())
                    .checkOutTime(each.checkOutTime())
                    .checkInDays(new HashSet<>(each.checkInDays()))
                    .checkOutDays(new HashSet<>(each.checkOutDays()))
                    .minNights(each.minNights())
                    .weeklyRates(each.weeklyRates())
                    .build();
            periods.add(schedules.save(period));
        }
    }

    private static SuppliedYacht.Schedule shapeOf(YachtSchedule period) {
        return new SuppliedYacht.Schedule(
                period.getValidFrom(),
                period.getValidTo(),
                period.getDeparture(),
                period.getBase(),
                period.getCheckInTime(),
                period.getCheckOutTime(),
                Set.copyOf(period.getCheckInDays()),
                Set.copyOf(period.getCheckOutDays()),
                period.getMinNights(),
                period.isWeeklyRates()
        );
    }
}
