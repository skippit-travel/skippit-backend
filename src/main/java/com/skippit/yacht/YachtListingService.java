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
import com.skippit.provider.ProviderType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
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

    public YachtListingService(
            YachtRepository repo,
            ExternalRefRepository refs,
            VesselRepository vessels,
            VesselOccupancyRepository occupancies,
            BookingRepository bookings,
            ProviderConnectionService connectionService
    ) {
        super(repo);
        this.refs = refs;
        this.vessels = vessels;
        this.occupancies = occupancies;
        this.bookings = bookings;
        this.connectionService = connectionService;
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
        if (!LISTING_STATUSES.contains(dto.status())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A listing is active, hidden, disabled or a draft");
        }
        ProviderConnection specs = source(yacht, dto.specsSource(), yacht.getSpecsConnection(), false);
        ProviderConnection presentation = source(yacht, dto.presentationSource(), yacht.getPresentationConnection(), false);
        ProviderConnection booking = source(yacht, dto.bookingSource(), yacht.getBookingConnection(), true);
        if (!Objects.equals(id(yacht.getBookingConnection()), id(booking))) {
            yacht.setBookingConnection(booking);
            yacht.setBookingSourceVersion(yacht.getBookingSourceVersion() + 1);
            yacht.setPaused(ListingPause.SOURCE_SWITCH);
        }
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

    public AdminYachtResponse link(Long id, AdminYachtReferenceDto dto) {
        Yacht yacht = requireLocked(id);
        Vessel vessel = yacht.getVessel();
        ProviderConnection connection = connectionService.require(dto.connection());
        Optional<ExternalRef> known = refs.findByConnectionIdAndKindAndScopeAndExternalKey(connection.getId(), ExternalRefKind.VESSEL, dto.scope(), dto.key());
        if (known.isPresent() && known.get().getVessel().getId().equals(vessel.getId())) {
            return response(yacht);
        }
        if (known.isPresent()) {
            absorb(vessel, known.get().getVessel());
            return response(yacht);
        }
        if (refs.findByConnectionIdAndVesselId(connection.getId(), vessel.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The connection already knows this yacht by another reference");
        }
        refs.save(ExternalRef.builder()
                .status(Status.ACTIVE)
                .connection(connection)
                .kind(ExternalRefKind.VESSEL)
                .scope(dto.scope())
                .externalKey(dto.key())
                .vessel(vessel)
                .build());
        return response(yacht);
    }

    public AdminYachtResponse resume(Long id) {
        Yacht yacht = requireLocked(id);
        if (yacht.getPaused() != ListingPause.SOURCE_SWITCH) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The listing is not waiting for a booking source switch");
        }
        ProviderConnection source = yacht.getBookingConnection();
        if (source != null && !source.usableForBooking()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The new booking source cannot take bookings");
        }
        if (source != null && source.getProvider() != ProviderType.LOCAL) {
            LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
            List<VesselOccupancy> blocked = occupancies.findFromConnectionEndingAfter(yacht.getVessel().getId(), source.getId(), today);
            bookings.findCommitmentsOfVesselEndingAfter(yacht.getVessel().getId(), today).stream()
                    .filter(booking -> !Objects.equals(id(booking.getBookingConnection()), source.getId()))
                    .filter(booking -> blocked.stream().noneMatch(block -> !block.getFrom().isAfter(booking.getFrom()) && !block.getTo().isBefore(booking.getTo())))
                    .findFirst()
                    .ifPresent(booking -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "The new booking source does not block booking " + booking.getId() + " yet");
                    });
        }
        yacht.setPaused(null);
        return response(yacht);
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
