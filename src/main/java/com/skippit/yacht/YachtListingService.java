package com.skippit.yacht;

import com.skippit.booking.BookingRepository;
import com.skippit.common.AbstractService;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.Status;
import com.skippit.provider.ExternalRef;
import com.skippit.provider.ExternalRefKind;
import com.skippit.provider.ExternalRefRepository;
import com.skippit.provider.ProviderConnection;
import com.skippit.provider.ProviderConnectionService;
import com.skippit.provider.ProviderGrantService;
import com.skippit.provider.ProviderType;
import com.skippit.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

@Service
public class YachtListingService extends AbstractService<Yacht, YachtRepository> {
    private static final Set<Status> LISTING_STATUSES = Set.of(Status.ACTIVE, Status.HIDDEN, Status.DISABLED, Status.DRAFT);

    private final ExternalRefRepository refs;
    private final VesselRepository vessels;
    private final VesselOccupancyRepository occupancies;
    private final BookingRepository bookings;
    private final ProviderConnectionService connectionService;
    private final BookingSourceSwitchRepository switches;
    private final UserRepository users;
    private final OwnershipReviewRepository reviews;
    private final ProviderGrantService grantService;

    public YachtListingService(
            YachtRepository repo,
            ExternalRefRepository refs,
            VesselRepository vessels,
            VesselOccupancyRepository occupancies,
            BookingRepository bookings,
            ProviderConnectionService connectionService,
            BookingSourceSwitchRepository switches,
            UserRepository users,
            OwnershipReviewRepository reviews,
            ProviderGrantService grantService
    ) {
        super(repo);
        this.refs = refs;
        this.vessels = vessels;
        this.occupancies = occupancies;
        this.bookings = bookings;
        this.connectionService = connectionService;
        this.switches = switches;
        this.users = users;
        this.reviews = reviews;
        this.grantService = grantService;
    }

    @Transactional(readOnly = true)
    public List<AdminYachtResponse> findAllForAdmin() {
        return repo.findAll().stream()
                .sorted(Comparator.comparing(Yacht::getId))
                .map(this::response)
                .toList();
    }

    public AdminYachtResponse update(Long id, AdminYachtDto dto) {
        Yacht yacht = requireLocked(id);
        if (!LISTING_STATUSES.contains(dto.status()) && dto.status() != yacht.getStatus()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A listing is active, hidden, disabled or a draft");
        }
        requireOwnerRules(yacht, dto);
        ProviderConnection specs = source(yacht, dto.specsSource(), yacht.getSpecsConnection(), false);
        ProviderConnection presentation = source(yacht, dto.presentationSource(), yacht.getPresentationConnection(), false);
        ProviderConnection booking = source(yacht, dto.bookingSource(), yacht.getBookingConnection(), true);
        switchBooking(yacht, booking);
        if (yacht.getCharterType() != dto.charterType()) {
            yacht.setCharterType(dto.charterType());
            yacht.setTermsVersion(yacht.getTermsVersion() + 1);
        }
        yacht.setSpecsConnection(specs);
        yacht.setPresentationConnection(presentation);
        if (specs == null && dto.maxPersons() != null) {
            yacht.setMaxPersons(dto.maxPersons());
        }
        if (presentation == null && dto.photos() != null) {
            yacht.setImages(dto.photos().stream().map(src -> YachtImage.builder().src(src).build()).toList());
            yacht.setMainImage(dto.photos().isEmpty() ? null : dto.photos().getFirst());
        }
        yacht.setManager(dto.manager());
        yacht.setUser(connectionService.owner(dto.manager(), dto.owner()));
        if (dto.status() == Status.ACTIVE && yacht.getStatus() != Status.ACTIVE) {
            yacht.setReview(null);
        }
        yacht.setStatus(dto.status());
        return response(yacht);
    }

    public void switchBooking(Yacht yacht, ProviderConnection booking) {
        if (Objects.equals(id(yacht.getBookingConnection()), id(booking))) return;
        BookingSourceSwitch pending = switches.findByYachtIdAndAcknowledgedAtIsNull(yacht.getId())
                .orElseGet(() -> BookingSourceSwitch.builder().yacht(yacht).from(yacht.getBookingConnection()).build());
        yacht.setBookingConnection(booking);
        yacht.setBookingSourceVersion(yacht.getBookingSourceVersion() + 1);
        yacht.setPaused(ListingPause.SOURCE_SWITCH);
        pending.setTo(booking);
        pending.setVersion(yacht.getBookingSourceVersion());
        pending.setSwitchedAt(LocalDateTime.now());
        switches.save(pending);
    }

    public AdminYachtResponse link(Long id, AdminYachtReferenceDto dto) {
        Yacht yacht = requireLocked(id);
        attach(yacht, connectionService.require(dto.connection()), dto.scope(), dto.key());
        return response(yacht);
    }

    public void attach(Yacht yacht, ProviderConnection connection, String scope, String key) {
        Vessel vessel = yacht.getVessel();
        Optional<ExternalRef> known = refs.findByConnectionIdAndKindAndScopeAndExternalKey(connection.getId(), ExternalRefKind.VESSEL, scope, key);
        if (known.isPresent() && known.get().getVessel().getId().equals(vessel.getId())) return;
        if (known.isPresent()) {
            absorb(vessel, known.get().getVessel());
            return;
        }
        if (refs.findByConnectionIdAndVesselId(connection.getId(), vessel.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The connection already knows this yacht by another reference");
        }
        refs.save(ExternalRef.builder()
                .status(Status.ACTIVE)
                .connection(connection)
                .kind(ExternalRefKind.VESSEL)
                .scope(scope)
                .externalKey(key)
                .vessel(vessel)
                .build());
    }

    public AdminYachtResponse resume(Long id, ResumeYachtDto dto, Long adminId) {
        Yacht yacht = requireLocked(id);
        if (yacht.getPaused() == ListingPause.ACCESS_LOST) {
            if (!yacht.getBookingSourceVersion().equals(dto.bookingSourceVersion())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "The listing is at booking source version " + yacht.getBookingSourceVersion());
            }
            if (!grantService.permitsBooking(yacht)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "The owner has no accepted booking access through this source: grant it again or switch the booking source");
            }
            yacht.setPaused(null);
            switches.findByYachtIdAndAcknowledgedAtIsNull(id).ifPresent(pending -> {
                pending.setVersion(yacht.getBookingSourceVersion());
                yacht.setPaused(ListingPause.SOURCE_SWITCH);
            });
            return response(yacht);
        }
        BookingSourceSwitch pending = switches.findByYachtIdAndAcknowledgedAtIsNull(id)
                .filter(found -> yacht.getPaused() == ListingPause.SOURCE_SWITCH)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "The listing is not waiting for a booking source switch"));
        if (!pending.getVersion().equals(dto.bookingSourceVersion())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The switch waiting for confirmation is booking source version " + pending.getVersion());
        }
        ProviderConnection target = yacht.getBookingConnection();
        if (target != null && !target.usableForBooking()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The new booking source cannot take bookings");
        }
        Stream.of(target, pending.getFrom())
                .filter(YachtListingService::external)
                .filter(connection -> connection.getId().equals(id(target)) || (connection.getStatus() == Status.ACTIVE && connection.isCanSync()))
                .filter(connection -> !connection.readCalendarSince(pending.getSwitchedAt()))
                .findFirst()
                .ifPresent(connection -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Connection " + connection.getId() + " has not read its calendar since the switch"
                            + (connection.isCanSync() ? "" : ", and it does not sync"));
                });
        if (external(target)) {
            requireBlockedBy(target, yacht.getVessel());
        }
        pending.setOldChannel(dto.oldChannel());
        pending.setAcknowledgedBy(users.getReferenceById(adminId));
        pending.setAcknowledgedAt(LocalDateTime.now());
        yacht.setPaused(null);
        return response(yacht);
    }

    private void requireOwnerRules(Yacht yacht, AdminYachtDto dto) {
        boolean ownerListing = yacht.getManager() == ListingManager.OWNER && yacht.getUser() != null;
        if (!ownerListing) return;
        boolean publishes = dto.status() == Status.ACTIVE || dto.status() == Status.HIDDEN;
        if (publishes && dto.status() != yacht.getStatus() && reviews.findOpen(yacht.getId(), ReviewKind.LISTING).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Publish an owner's listing by approving its review");
        }
        if (dto.manager() == ListingManager.OWNER && !yacht.getUser().getId().equals(dto.owner())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An owner's listing changes hands only through an approved claim");
        }
    }

    private record Commitment(String name, LocalDate from, LocalDate to) {}

    private void requireBlockedBy(ProviderConnection target, Vessel vessel) {
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        List<VesselOccupancy> blocks = occupancies.findOfVesselEndingAfter(vessel.getId(), today);
        List<VesselOccupancy> targetBlocks = blocks.stream()
                .filter(block -> target.getId().equals(id(block.getConnection())))
                .toList();
        Stream.concat(
                        bookings.findCommitmentsOfVesselEndingAfter(vessel.getId(), today).stream()
                                .filter(booking -> !target.getId().equals(id(booking.getBookingConnection())))
                                .map(booking -> new Commitment("booking " + booking.getId(), booking.getFrom(), booking.getTo())),
                        blocks.stream()
                                .filter(block -> !target.getId().equals(id(block.getConnection())))
                                .map(block -> new Commitment("the dates from " + block.getFrom() + " to " + block.getTo(), block.getFrom(), block.getTo())))
                .filter(commitment -> !covers(targetBlocks, commitment.from().isBefore(today) ? today : commitment.from(), commitment.to()))
                .findFirst()
                .ifPresent(commitment -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "The new booking source does not block " + commitment.name() + " yet");
                });
    }

    private static boolean covers(List<VesselOccupancy> blocksByStart, LocalDate from, LocalDate to) {
        LocalDate reached = from;
        for (VesselOccupancy block : blocksByStart) {
            if (block.getFrom().isAfter(reached)) break;
            if (block.getTo().isAfter(reached)) reached = block.getTo();
        }
        return !reached.isBefore(to);
    }

    private static boolean external(ProviderConnection connection) {
        return connection != null && connection.getProvider() != ProviderType.LOCAL;
    }

    private void absorb(Vessel vessel, Vessel duplicate) {
        Stream.of(vessel.getId(), duplicate.getId()).sorted().forEach(vessels::lockById);
        List<Yacht> duplicateListings = repo.findAllByVesselId(duplicate.getId());
        boolean published = duplicateListings.stream()
                .anyMatch(listing -> listing.getStatus() == Status.ACTIVE && Boolean.TRUE.equals(listing.getCurrent()) && listing.getReview() == null);
        if (published || bookings.existsByVesselId(duplicate.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The reference belongs to another published or booked yacht");
        }
        List<ExternalRef> moved = refs.findAllByVesselIdOrderById(duplicate.getId());
        for (ExternalRef ref : moved) {
            if (refs.findByConnectionIdAndVesselId(ref.getConnection().getId(), vessel.getId()).isPresent()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Both yachts are known to connection " + ref.getConnection().getId());
            }
        }
        duplicateListings.forEach(listing -> {
            listing.setCurrent(false);
            listing.setStatus(Status.DELETED);
        });
        duplicate.setStatus(Status.DELETED);
        moved.forEach(ref -> ref.setVessel(vessel));
        occupancies.moveToVessel(duplicate, vessel);
        vessels.save(duplicate);
    }

    private ProviderConnection source(Yacht yacht, Long connectionId, ProviderConnection current, boolean booking) {
        if (connectionId == null) return null;
        if (connectionId.equals(id(current))) return current;
        ProviderConnection connection = connectionService.require(connectionId);
        if (connection.getStatus() != Status.ACTIVE || (booking && !connection.isCanBook())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Connection " + connectionId + " cannot supply this listing");
        }
        if (refs.findByConnectionIdAndVesselId(connectionId, yacht.getVessel().getId()).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Connection " + connectionId + " does not know this yacht");
        }
        return connection;
    }

    private Yacht requireLocked(Long id) {
        Long vesselId = repo.findVesselId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        vessels.lockById(vesselId);
        return require(id);
    }

    private Yacht require(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private AdminYachtResponse response(Yacht yacht) {
        return AdminYachtResponse.from(yacht, refs.findAllByVesselIdOrderById(yacht.getVessel().getId()));
    }

    private static Long id(ProviderConnection connection) {
        return connection == null ? null : connection.getId();
    }
}
