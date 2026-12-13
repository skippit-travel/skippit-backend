package com.skippit.provider;

import com.skippit.common.Status;
import com.skippit.user.User;
import com.skippit.user.UserFacade;
import com.skippit.yacht.BookingSourceSwitch;
import com.skippit.yacht.BookingSourceSwitchRepository;
import com.skippit.yacht.ListingManager;
import com.skippit.yacht.ListingPause;
import com.skippit.yacht.OwnershipReview;
import com.skippit.yacht.OwnershipReviewService;
import com.skippit.yacht.ReviewKind;
import com.skippit.yacht.ReviewProposal;
import com.skippit.yacht.ReviewState;
import com.skippit.yacht.OwnershipReviewRepository;
import com.skippit.yacht.VesselRepository;
import com.skippit.yacht.Yacht;
import com.skippit.yacht.YachtRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class OwnerImportService {
    @PersistenceContext
    private EntityManager entityManager;

    private final ProviderGrantRepository grants;
    private final ProviderConnectionService connectionService;
    private final ProviderConnectionRepository connections;
    private final ExternalRefRepository refs;
    private final YachtRepository yachts;
    private final VesselRepository vessels;
    private final YachtImporter importer;
    private final OwnershipReviewService reviewService;
    private final OwnershipReviewRepository reviews;
    private final BookingSourceSwitchRepository switches;
    private final UserFacade userFacade;

    public OwnerImportService(
            ProviderGrantRepository grants,
            ProviderConnectionService connectionService,
            ProviderConnectionRepository connections,
            ExternalRefRepository refs,
            YachtRepository yachts,
            VesselRepository vessels,
            YachtImporter importer,
            OwnershipReviewService reviewService,
            OwnershipReviewRepository reviews,
            BookingSourceSwitchRepository switches,
            UserFacade userFacade
    ) {
        this.grants = grants;
        this.connectionService = connectionService;
        this.connections = connections;
        this.refs = refs;
        this.yachts = yachts;
        this.vessels = vessels;
        this.importer = importer;
        this.reviewService = reviewService;
        this.reviews = reviews;
        this.switches = switches;
        this.userFacade = userFacade;
    }

    private record Match(PreviewOutcome outcome, Yacht listing, String detail) {}

    public OwnerImportPreviewResponse preview(Long ownerId, Long grantId) {
        ProviderGrant grant = requireUsable(grants.findByIdAndOwnerId(grantId, ownerId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        ProviderConnection connection = grant.getConnection();
        Map<GrantedVessel, SuppliedYacht> supplied = supplied(grant);
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        List<OwnerImportPreviewResponse.PreviewBoat> boats = grant.getVessels().stream()
                .sorted(Comparator.comparing(GrantedVessel::scope).thenComparing(GrantedVessel::key))
                .map(vessel -> {
                    SuppliedYacht yacht = supplied.get(vessel);
                    Match match = match(grant, vessel, yacht);
                    return new OwnerImportPreviewResponse.PreviewBoat(
                            vessel.scope(),
                            vessel.key(),
                            yacht == null ? null : yacht.specs().name(),
                            yacht == null ? null : modelName(yacht),
                            yacht == null || yacht.operator() == null ? null : yacht.operator().name(),
                            yacht == null || !grant.isPresentation() ? null : yacht.mainPhoto(),
                            yacht == null ? 0 : yacht.schedules().size(),
                            match.outcome(),
                            match.listing() == null ? null : match.listing().getId(),
                            match.listing() == null ? null : match.listing().getName(),
                            match.detail());
                })
                .toList();
        return new OwnerImportPreviewResponse(grant.getId(), connection.getProvider(), grant.permitsOnce(), grant.permitsSync(),
                grant.isPresentation(), grant.isCalendar(), grant.permitsBooking(), boats);
    }

    public OwnerImportResponse commit(Long ownerId, Long grantId, OwnerImportDto dto) {
        grants.findByIdAndOwnerId(grantId, ownerId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        ProviderGrant grant = requireUsable(grants.findLockedById(grantId).orElseThrow());
        connections.lockById(grant.getConnection().getId());
        entityManager.refresh(grant.getConnection());
        requireUsable(grant);
        boolean sync = dto.mode() == ImportMode.SYNC;
        if (sync ? !grant.permitsSync() : !grant.permitsOnce()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, sync ? "This access does not include continuous sync" : "This access does not include a one-time import");
        }
        if (dto.presentation() && !grant.isPresentation()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This access does not include photos and descriptions");
        }
        if (dto.calendar() && (sync ? !grant.permitsBooking() : !grant.isCalendar())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, sync ? "This access does not include bookings through the provider" : "This access does not include the calendar");
        }
        User owner = userFacade.convertToBusiness(ownerId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Map<GrantedVessel, SuppliedYacht> supplied = supplied(grant);
        ImportRequest request = ImportRequest.byOwner(dto.mode(), owner, dto.presentation(), dto.calendar());
        List<OwnerImportResponse.ImportResult> results = new ArrayList<>();
        Set<GrantedVessel> handled = new HashSet<>();
        for (OwnerImportDto.ImportBoatDto boat : dto.boats()) {
            GrantedVessel vessel = new GrantedVessel(boat.scope(), boat.key());
            if (!handled.add(vessel)) continue;
            results.add(commit(grant, owner, request, vessel, supplied.get(vessel), boat));
        }
        return new OwnerImportResponse(results);
    }

    private OwnerImportResponse.ImportResult commit(ProviderGrant grant, User owner, ImportRequest request, GrantedVessel vessel, SuppliedYacht yacht, OwnerImportDto.ImportBoatDto boat) {
        if (!grant.covers(vessel.scope(), vessel.key())) {
            return refused(vessel, "This yacht is not part of the access staff granted");
        }
        Match match = match(grant, vessel, yacht);
        Long matchedId = match.listing() == null ? null : match.listing().getId();
        if (match.outcome() != boat.expected()) {
            return refused(vessel, "The yacht changed since the preview: preview again");
        }
        switch (match.outcome()) {
            case CONFLICTED, UNAVAILABLE -> {
                return refused(vessel, match.detail());
            }
            case MINE -> {
                return connect(grant, request, vessel, match.listing());
            }
            case KNOWN -> {
                if (!Objects.equals(boat.listing(), matchedId)) return refused(vessel, "The yacht changed since the preview: preview again");
                return claim(grant, owner, request, vessel, yacht, match.listing());
            }
            default -> {
                if (boat.listing() != null) {
                    Yacht target = target(owner, boat.listing(), matchedId);
                    if (target == null) return refused(vessel, "Choose the matching listing or one of your own listings");
                    return claim(grant, owner, request, vessel, yacht, target);
                }
                importer.apply(grant.getConnection(), request, vessel.scope(), List.of(yacht), false);
                Yacht created = refs.findByConnectionIdAndKindAndScopeAndExternalKey(grant.getConnection().getId(), ExternalRefKind.VESSEL, vessel.scope(), vessel.key())
                        .flatMap(ref -> yachts.findByVesselIdAndCurrentTrue(ref.getVessel().getId()))
                        .orElseThrow();
                OwnershipReview review = reviewService.listing(owner, created);
                return new OwnerImportResponse.ImportResult(vessel.scope(), vessel.key(), OwnerImportResponse.ImportResultOutcome.IMPORTED, created.getId(), review.getId(), null);
            }
        }
    }

    private OwnerImportResponse.ImportResult claim(ProviderGrant grant, User owner, ImportRequest request, GrantedVessel vessel, SuppliedYacht yacht, Yacht listing) {
        OwnershipReview review = reviewService.claim(owner, listing, grant, vessel.scope(), vessel.key(),
                ReviewProposal.claim(yacht.specs().name(), modelName(yacht), request.mode(), request.presentation(), request.calendar()));
        if (review.getState() == ReviewState.PENDING) {
            return refused(vessel, "Your claim of this yacht is already waiting for staff");
        }
        return new OwnerImportResponse.ImportResult(vessel.scope(), vessel.key(), OwnerImportResponse.ImportResultOutcome.CLAIM_DRAFTED, listing.getId(), review.getId(), null);
    }

    private OwnerImportResponse.ImportResult connect(ProviderGrant grant, ImportRequest request, GrantedVessel vessel, Yacht listing) {
        if (request.mode() != ImportMode.SYNC) {
            return refused(vessel, "This yacht is already your listing: choose continuous sync to connect it");
        }
        vessels.lockById(listing.getVessel().getId());
        entityManager.refresh(listing);
        ProviderConnection connection = grant.getConnection();
        listing.setSpecsConnection(connection);
        if (request.presentation()) {
            listing.setPresentationConnection(connection);
        }
        if (request.calendar() && !Objects.equals(id(listing.getBookingConnection()), connection.getId())) {
            BookingSourceSwitch pending = switches.findByYachtIdAndAcknowledgedAtIsNull(listing.getId())
                    .orElseGet(() -> BookingSourceSwitch.builder().yacht(listing).from(listing.getBookingConnection()).build());
            listing.setBookingConnection(connection);
            listing.setBookingSourceVersion(listing.getBookingSourceVersion() + 1);
            listing.setPaused(ListingPause.SOURCE_SWITCH);
            pending.setTo(connection);
            pending.setVersion(listing.getBookingSourceVersion());
            pending.setSwitchedAt(LocalDateTime.now());
            switches.save(pending);
        }
        listing.setRevision(listing.getRevision() + 1);
        return new OwnerImportResponse.ImportResult(vessel.scope(), vessel.key(), OwnerImportResponse.ImportResultOutcome.CONNECTED, listing.getId(), null,
                listing.getPaused() == ListingPause.SOURCE_SWITCH ? "Staff confirm the calendar switch before new bookings" : null);
    }

    private Match match(ProviderGrant grant, GrantedVessel vessel, SuppliedYacht yacht) {
        Long ownerId = grant.getOwner().getId();
        Optional<ExternalRef> ref = refs.findByConnectionIdAndKindAndScopeAndExternalKey(grant.getConnection().getId(), ExternalRefKind.VESSEL, vessel.scope(), vessel.key());
        if (ref.isPresent()) {
            Optional<Yacht> listing = yachts.findByVesselIdAndCurrentTrue(ref.get().getVessel().getId()).filter(found -> found.getStatus() != Status.DELETED);
            if (listing.isEmpty()) return new Match(PreviewOutcome.UNAVAILABLE, null, "Skippit knows this yacht without a listing: contact staff");
            return known(listing.get(), ownerId, PreviewOutcome.KNOWN);
        }
        if (yacht == null) return new Match(PreviewOutcome.UNAVAILABLE, null, "The provider does not offer this yacht right now");
        List<Yacht> similar = similar(yacht);
        if (similar.isEmpty()) return new Match(PreviewOutcome.NEW, null, null);
        Match first = known(similar.getFirst(), ownerId, PreviewOutcome.POSSIBLE_MATCH);
        if (first.outcome() == PreviewOutcome.MINE) return new Match(PreviewOutcome.POSSIBLE_MATCH, first.listing(), "Looks like your listing " + first.listing().getName());
        return first;
    }

    private Match known(Yacht listing, Long ownerId, PreviewOutcome outcome) {
        if (listing.getManager() == ListingManager.OWNER && listing.getUser() != null) {
            if (listing.getUser().getId().equals(ownerId)) return new Match(PreviewOutcome.MINE, listing, null);
            return new Match(PreviewOutcome.CONFLICTED, listing, "Another owner manages this yacht: contact staff");
        }
        boolean claimedByOther = reviews.findAllByYachtIdAndKindAndStateIn(listing.getId(), ReviewKind.CLAIM, EnumSet.of(ReviewState.PENDING)).stream()
                .anyMatch(review -> !review.getOwner().getId().equals(ownerId));
        if (claimedByOther) return new Match(PreviewOutcome.CONFLICTED, listing, "Another owner's claim of this yacht is waiting for staff");
        return new Match(outcome, listing, outcome == PreviewOutcome.KNOWN ? "Skippit already lists this yacht: claim it with proof of ownership"
                : "Skippit lists a yacht with the same name and model: claim it with proof, or import a new listing");
    }

    private List<Yacht> similar(SuppliedYacht yacht) {
        String name = yacht.specs().name();
        String model = modelName(yacht);
        if (name == null || name.isBlank() || model == null) return List.of();
        return entityManager.createQuery("select y from Yacht y where y.current = true and y.status <> :deleted and lower(y.vessel.name) = lower(:name) "
                        + "and lower(y.vessel.model.name) = lower(:model) order by y.id", Yacht.class)
                .setParameter("deleted", Status.DELETED)
                .setParameter("name", name.trim())
                .setParameter("model", model)
                .getResultList();
    }

    private Yacht target(User owner, Long listingId, Long matchedId) {
        Yacht listing = yachts.findById(listingId).filter(found -> Boolean.TRUE.equals(found.getCurrent()) && found.getStatus() != Status.DELETED).orElse(null);
        if (listing == null) return null;
        if (listingId.equals(matchedId)) return listing;
        boolean own = listing.getManager() == ListingManager.OWNER && listing.getUser() != null && listing.getUser().getId().equals(owner.getId());
        return own ? listing : null;
    }

    private Map<GrantedVessel, SuppliedYacht> supplied(ProviderGrant grant) {
        Map<GrantedVessel, SuppliedYacht> supplied = new HashMap<>();
        connectionService.catalogue(grant.getConnection()).supply(grant.getConnection())
                .forEach((scope, fleet) -> fleet.forEach(yacht -> {
                    GrantedVessel vessel = new GrantedVessel(scope, yacht.key());
                    if (grant.covers(scope, yacht.key())) supplied.put(vessel, yacht);
                }));
        return supplied;
    }

    private static ProviderGrant requireUsable(ProviderGrant grant) {
        if (!grant.isUsable()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This access is not granted and accepted, or its connection is off");
        }
        return grant;
    }

    private static String modelName(SuppliedYacht yacht) {
        return yacht.specs().model() == null ? null : yacht.specs().model().getName();
    }

    private static OwnerImportResponse.ImportResult refused(GrantedVessel vessel, String detail) {
        return new OwnerImportResponse.ImportResult(vessel.scope(), vessel.key(), OwnerImportResponse.ImportResultOutcome.REFUSED, null, null, detail);
    }

    private static Long id(ProviderConnection connection) {
        return connection == null ? null : connection.getId();
    }
}
