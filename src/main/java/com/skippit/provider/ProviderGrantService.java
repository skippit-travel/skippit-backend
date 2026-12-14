package com.skippit.provider;

import com.skippit.booking.Booking;
import com.skippit.booking.BookingRepository;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.Status;
import com.skippit.user.User;
import com.skippit.user.UserRepository;
import com.skippit.yacht.ListingManager;
import com.skippit.yacht.ListingPause;
import com.skippit.yacht.VesselRepository;
import com.skippit.yacht.Yacht;
import com.skippit.yacht.YachtRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProviderGrantService {
    private final ProviderGrantRepository grants;
    private final ProviderConnectionService connectionService;
    private final ProviderConnectionRepository connections;
    private final ExternalRefRepository refs;
    private final YachtRepository yachts;
    private final VesselRepository vessels;
    private final BookingRepository bookings;
    private final UserRepository users;

    public ProviderGrantService(
            ProviderGrantRepository grants,
            ProviderConnectionService connectionService,
            ProviderConnectionRepository connections,
            ExternalRefRepository refs,
            YachtRepository yachts,
            VesselRepository vessels,
            BookingRepository bookings,
            UserRepository users
    ) {
        this.grants = grants;
        this.connectionService = connectionService;
        this.connections = connections;
        this.refs = refs;
        this.yachts = yachts;
        this.vessels = vessels;
        this.bookings = bookings;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<OwnerProviderResponse> providers() {
        return Arrays.stream(ProviderType.values())
                .filter(connectionService::ownerAccess)
                .map(OwnerProviderResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OwnerGrantResponse> findForOwner(Long ownerId) {
        return grants.findAllByOwnerIdOrderByIdDesc(ownerId).stream().map(OwnerGrantResponse::from).toList();
    }

    public OwnerGrantResponse request(Long ownerId, OwnerGrantRequestDto dto) {
        if (!connectionService.ownerAccess(dto.provider())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owners cannot connect this provider");
        }
        boolean open = grants.findAllByOwnerIdOrderByIdDesc(ownerId).stream()
                .anyMatch(grant -> grant.getState() == GrantState.REQUESTED && grant.getProvider() == dto.provider());
        if (open) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A request for this provider is already waiting for staff");
        }
        return OwnerGrantResponse.from(grants.save(ProviderGrant.builder()
                .status(Status.ACTIVE)
                .owner(users.getReferenceById(ownerId))
                .provider(dto.provider())
                .account(dto.account().trim())
                .note(dto.note() == null || dto.note().isBlank() ? null : dto.note().trim())
                .state(GrantState.REQUESTED)
                .build()));
    }

    public OwnerGrantResponse consent(Long ownerId, Long grantId) {
        ProviderGrant grant = lockOwned(ownerId, grantId);
        if (grant.getState() != GrantState.GRANTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Staff have not granted this access");
        }
        if (grant.getConsentedAt() == null) {
            grant.setConsentedAt(LocalDateTime.now());
        }
        return OwnerGrantResponse.from(grant);
    }

    public OwnerGrantResponse disconnect(Long ownerId, Long grantId) {
        ProviderGrant grant = lockOwned(ownerId, grantId);
        if (grant.getState() != GrantState.REQUESTED && grant.getState() != GrantState.GRANTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This access has already ended");
        }
        end(grant, grant.getState() == GrantState.REQUESTED ? GrantState.REJECTED : GrantState.REVOKED,
                "Disconnected by the owner", grant.getOwner());
        return OwnerGrantResponse.from(grant);
    }

    @Transactional(readOnly = true)
    public List<AdminGrantResponse> findAllForAdmin() {
        return grants.findAllByOrderByIdDesc().stream().map(AdminGrantResponse::from).toList();
    }

    public AdminGrantResponse grant(Long grantId, AdminGrantDto dto, Long adminId) {
        ProviderGrant grant = lock(grantId);
        if (grant.getState() == GrantState.REJECTED || grant.getState() == GrantState.REVOKED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The owner must request access again");
        }
        ProviderConnection connection = connectionService.require(dto.connection());
        if (connection.getProvider() != grant.getProvider() || connection.getOwner() != null || connection.getStatus() != Status.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Grant access only through an active Skippit connection of the same provider");
        }
        if (grant.getConnection() != null && !grant.getConnection().getId().equals(connection.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Revoke this access and grant a new one to change the connection");
        }
        if (dto.canBook() && (!dto.canSync() || !dto.calendar())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking access needs calendar sync");
        }
        if (!dto.canImport() && !dto.canSync()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Grant at least a one-time import or sync");
        }
        Set<GrantedVessel> granted = dto.vessels().stream().map(vessel -> new GrantedVessel(vessel.scope().trim(), vessel.key().trim())).collect(Collectors.toSet());
        for (GrantedVessel vessel : granted) {
            boolean elsewhere = grants.findGrantedFor(connection.getId(), vessel.scope(), vessel.key()).stream()
                    .anyMatch(other -> !other.getId().equals(grant.getId()) && !other.getOwner().getId().equals(grant.getOwner().getId()));
            if (elsewhere) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Yacht " + vessel.key() + " is already granted to another owner");
            }
        }
        boolean changed = grant.getState() != GrantState.GRANTED
                || !grant.getVessels().equals(granted)
                || grant.isCanImport() != dto.canImport()
                || grant.isCanSync() != dto.canSync()
                || grant.isCanBook() != dto.canBook()
                || grant.isPresentation() != dto.presentation()
                || grant.isCalendar() != dto.calendar();
        if (!changed) return AdminGrantResponse.from(grant);
        Set<GrantedVessel> before = Set.copyOf(grant.getVessels());
        boolean wasGranted = grant.getState() == GrantState.GRANTED;
        boolean widened = !wasGranted || !before.containsAll(granted)
                || dto.canImport() && !grant.isCanImport()
                || dto.canSync() && !grant.isCanSync()
                || dto.canBook() && !grant.isCanBook()
                || dto.presentation() && !grant.isPresentation()
                || dto.calendar() && !grant.isCalendar();
        grant.setConnection(connection);
        grant.getVessels().clear();
        grant.getVessels().addAll(granted);
        grant.setCanImport(dto.canImport());
        grant.setCanSync(dto.canSync());
        grant.setCanBook(dto.canBook());
        grant.setPresentation(dto.presentation());
        grant.setCalendar(dto.calendar());
        grant.setState(GrantState.GRANTED);
        grant.setReason(null);
        grant.setDecidedBy(users.getReferenceById(adminId));
        grant.setDecidedAt(LocalDateTime.now());
        if (widened) {
            grant.setConsentedAt(null);
        }
        if (wasGranted) {
            before.forEach(vessel -> withdraw(grant, vessel, !granted.contains(vessel)));
        }
        return AdminGrantResponse.from(grant);
    }

    public AdminGrantResponse reject(Long grantId, GrantReasonDto dto, Long adminId) {
        ProviderGrant grant = lock(grantId);
        if (grant.getState() != GrantState.REQUESTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only a request waiting for staff can be rejected");
        }
        end(grant, GrantState.REJECTED, dto.reason().trim(), users.getReferenceById(adminId));
        return AdminGrantResponse.from(grant);
    }

    public AdminGrantResponse revoke(Long grantId, GrantReasonDto dto, Long adminId) {
        ProviderGrant grant = lock(grantId);
        if (grant.getState() != GrantState.GRANTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only granted access can be revoked");
        }
        end(grant, GrantState.REVOKED, dto.reason().trim(), users.getReferenceById(adminId));
        return AdminGrantResponse.from(grant);
    }

    public List<CatalogueBoatResponse> catalogue(Long connectionId) {
        ProviderConnection connection = connectionService.require(connectionId);
        // reading the supply stores the provider's dictionaries; a read-only view must leave them unchanged
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        return connectionService.catalogue(connection).supply(connection).entrySet().stream()
                .flatMap(fleet -> fleet.getValue().stream().map(yacht -> new CatalogueBoatResponse(
                        fleet.getKey(),
                        yacht.key(),
                        yacht.specs().name(),
                        yacht.specs().model() == null ? null : yacht.specs().model().getName(),
                        yacht.operator() == null ? null : yacht.operator().name(),
                        refs.findByConnectionIdAndKindAndScopeAndExternalKey(connection.getId(), ExternalRefKind.VESSEL, fleet.getKey(), yacht.key())
                                .flatMap(ref -> yachts.findByVesselIdAndCurrentTrue(ref.getVessel().getId()))
                                .map(Yacht::getId)
                                .orElse(null))))
                .toList();
    }

    public boolean permitsBooking(Yacht yacht) {
        ProviderConnection connection = yacht.getBookingConnection();
        if (connection == null || yacht.getManager() != ListingManager.OWNER || yacht.getUser() == null) return false;
        Optional<ExternalRef> ref = refs.findByConnectionIdAndVesselId(connection.getId(), yacht.getVessel().getId());
        return ref.isPresent() && grants.findGrantedOf(yacht.getUser().getId(), connection.getId()).stream()
                .anyMatch(grant -> grant.isUsable() && grant.covers(ref.get().getScope(), ref.get().getExternalKey()) && grant.permitsBooking());
    }

    private void end(ProviderGrant grant, GrantState state, String reason, User actor) {
        boolean wasGranted = grant.getState() == GrantState.GRANTED;
        grant.setState(state);
        grant.setReason(reason);
        grant.setDecidedBy(actor);
        grant.setDecidedAt(LocalDateTime.now());
        if (wasGranted) {
            grant.getVessels().forEach(vessel -> withdraw(grant, vessel, true));
        }
    }

    private void withdraw(ProviderGrant grant, GrantedVessel granted, boolean lost) {
        ProviderConnection connection = grant.getConnection();
        List<ProviderGrant> others = grants.findGrantedOf(grant.getOwner().getId(), connection.getId()).stream()
                .filter(other -> !other.getId().equals(grant.getId()) && other.isUsable() && other.covers(granted.scope(), granted.key()))
                .toList();
        boolean keepsSync = !lost && grant.permitsSync() || others.stream().anyMatch(ProviderGrant::permitsSync);
        boolean keepsPresentation = !lost && grant.permitsSync() && grant.isPresentation()
                || others.stream().anyMatch(other -> other.permitsSync() && other.isPresentation());
        boolean keepsBooking = !lost && grant.permitsBooking() || others.stream().anyMatch(ProviderGrant::permitsBooking);
        Optional<Yacht> found = refs.findByConnectionIdAndKindAndScopeAndExternalKey(connection.getId(), ExternalRefKind.VESSEL, granted.scope(), granted.key())
                .flatMap(ref -> {
                    vessels.lockById(ref.getVessel().getId());
                    return yachts.findByVesselIdAndCurrentTrue(ref.getVessel().getId());
                })
                .filter(yacht -> yacht.getManager() == ListingManager.OWNER && yacht.getUser() != null
                        && yacht.getUser().getId().equals(grant.getOwner().getId()));
        if (found.isEmpty()) return;
        Yacht yacht = found.get();
        if (is(yacht.getSpecsConnection(), connection) && !keepsSync) {
            yacht.setSpecsConnection(null);
        }
        if (is(yacht.getPresentationConnection(), connection) && !keepsPresentation) {
            yacht.setPresentationConnection(null);
        }
        if (is(yacht.getBookingConnection(), connection) && !keepsBooking) {
            yacht.setPaused(ListingPause.ACCESS_LOST);
            yacht.setBookingSourceVersion(yacht.getBookingSourceVersion() + 1);
            LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
            bookings.findCommitmentsOfVesselEndingAfter(yacht.getVessel().getId(), today).stream()
                    .filter(booking -> is(booking.getBookingConnection(), connection))
                    .filter(booking -> booking.getSupplierTask() == null)
                    .forEach(booking -> booking.setSupplierTask(accessLost(booking, connection)));
        }
    }

    private static String accessLost(Booking booking, ProviderConnection connection) {
        return "The owner's booking access through " + connection.getName() + " ended: confirm booking " + booking.getId() + " with the supplier directly";
    }

    private static boolean is(ProviderConnection source, ProviderConnection connection) {
        return source != null && Objects.equals(source.getId(), connection.getId());
    }

    private ProviderGrant lock(Long grantId) {
        return grants.findLockedById(grantId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private ProviderGrant lockOwned(Long ownerId, Long grantId) {
        grants.findByIdAndOwnerId(grantId, ownerId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return lock(grantId);
    }
}
