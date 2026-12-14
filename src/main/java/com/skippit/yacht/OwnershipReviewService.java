package com.skippit.yacht;

import com.skippit.common.Status;
import com.skippit.provider.ExternalRefKind;
import com.skippit.provider.ExternalRefRepository;
import com.skippit.provider.ImportMode;
import com.skippit.provider.ProviderConnection;
import com.skippit.provider.ProviderGrant;
import com.skippit.storage.MediaKeys;
import com.skippit.storage.S3ObjectStorage;
import com.skippit.storage.SkippitFile;
import com.skippit.storage.SkippitFileRepository;
import com.skippit.storage.UploadFacade;
import com.skippit.storage.UploadType;
import com.skippit.user.User;
import com.skippit.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class OwnershipReviewService {
    private static final int MAX_PROOFS = 10;
    private static final Set<Status> PUBLISHED = Set.of(Status.ACTIVE, Status.HIDDEN, Status.DISABLED);
    private static final List<SkippitFile.ContentType> PROOF_TYPES = List.of(SkippitFile.ContentType.PDF, SkippitFile.ContentType.JPEG, SkippitFile.ContentType.PJPEG, SkippitFile.ContentType.PNG);

    @PersistenceContext
    private EntityManager entityManager;

    private final OwnershipReviewRepository reviews;
    private final YachtRepository yachts;
    private final VesselRepository vessels;
    private final OwnerYachtService ownerYachtService;
    private final YachtListingService listingService;
    private final ExternalRefRepository refs;
    private final UploadFacade uploadFacade;
    private final SkippitFileRepository files;
    private final S3ObjectStorage storage;
    private final UserRepository users;
    private final TransactionTemplate transaction;

    public OwnershipReviewService(
            OwnershipReviewRepository reviews,
            YachtRepository yachts,
            VesselRepository vessels,
            OwnerYachtService ownerYachtService,
            YachtListingService listingService,
            ExternalRefRepository refs,
            UploadFacade uploadFacade,
            SkippitFileRepository files,
            S3ObjectStorage storage,
            UserRepository users,
            TransactionTemplate transaction
    ) {
        this.reviews = reviews;
        this.yachts = yachts;
        this.vessels = vessels;
        this.ownerYachtService = ownerYachtService;
        this.listingService = listingService;
        this.refs = refs;
        this.uploadFacade = uploadFacade;
        this.files = files;
        this.storage = storage;
        this.users = users;
        this.transaction = transaction;
    }

    public record Proof(byte[] content, String contentType, String name) {}

    @Transactional(readOnly = true)
    public List<OwnerReviewResponse> findForOwner(Long userId) {
        return reviews.findAllByOwnerIdOrderByIdDesc(userId).stream()
                .filter(review -> review.getState() != ReviewState.WITHDRAWN)
                .map(OwnerReviewResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OwnerReviewResponse findForOwner(Long userId, Long reviewId) {
        return OwnerReviewResponse.from(requireOwned(userId, reviewId));
    }

    public OwnershipReview claim(User owner, Yacht yacht, ProviderGrant grant, String scope, String key, ReviewProposal proposal) {
        OwnershipReview review = reviews.findFirstByOwnerIdAndYachtIdAndKindAndStateInOrderByIdDesc(owner.getId(), yacht.getId(), ReviewKind.CLAIM,
                        EnumSet.of(ReviewState.DRAFT, ReviewState.REJECTED, ReviewState.PENDING))
                .orElseGet(() -> OwnershipReview.builder().status(Status.ACTIVE).kind(ReviewKind.CLAIM).state(ReviewState.DRAFT).owner(owner).yacht(yacht).build());
        if (review.getState() == ReviewState.PENDING) return review;
        review.setGrant(grant);
        review.setScope(scope);
        review.setExternalKey(key);
        review.setProposal(proposal);
        return reviews.save(review);
    }

    public OwnershipReview listing(User owner, Yacht yacht) {
        return reviews.save(OwnershipReview.builder().status(Status.ACTIVE).kind(ReviewKind.LISTING).state(ReviewState.DRAFT).owner(owner).yacht(yacht).build());
    }

    @Transactional(propagation = Propagation.NEVER)
    public OwnerReviewResponse addProof(Long userId, Long reviewId, MultipartFile file) throws IOException {
        if (file == null || file.isEmpty() || !PROOF_TYPES.contains(SkippitFile.ContentType.get(file.getContentType()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A proof is a PDF, JPEG or PNG file");
        }
        transaction.executeWithoutResult(status -> requireRoomForProof(requireEditable(userId, reviewId)));
        SkippitFile uploaded = uploadFacade.upload(userId, UploadType.OWNERSHIP_PROOF, file, null);
        try {
            return transaction.execute(status -> {
                OwnershipReview review = requireRoomForProof(requireEditable(userId, reviewId));
                review.getProofs().add(files.findById(uploaded.getId()).orElseThrow());
                return OwnerReviewResponse.from(review);
            });
        } catch (RuntimeException failure) {
            transaction.executeWithoutResult(status -> files.deleteById(uploaded.getId()));
            throw failure;
        }
    }

    private static OwnershipReview requireRoomForProof(OwnershipReview review) {
        if (review.getProofs().size() >= MAX_PROOFS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A review holds at most " + MAX_PROOFS + " proofs");
        }
        return review;
    }

    public OwnerReviewResponse deleteProof(Long userId, Long reviewId, Long fileId) {
        OwnershipReview review = requireEditable(userId, reviewId);
        SkippitFile proof = review.getProofs().stream().filter(file -> file.getId().equals(fileId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        review.getProofs().remove(proof);
        entityManager.flush();
        files.delete(proof);
        return OwnerReviewResponse.from(review);
    }

    @Transactional(readOnly = true)
    public Proof ownerProof(Long userId, Long reviewId, Long fileId) {
        return proof(requireOwned(userId, reviewId), fileId);
    }

    @Transactional(readOnly = true)
    public Proof adminProof(Long reviewId, Long fileId) {
        return proof(require(reviewId), fileId);
    }

    private Proof proof(OwnershipReview review, Long fileId) {
        SkippitFile file = review.getProofs().stream().filter(proof -> proof.getId().equals(fileId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        byte[] content = storage.getPrivate(MediaKeys.key(file.getFilename(), file.getContentType(), SkippitFile.SIZE.ORIGINAL));
        return new Proof(content, file.getContentType().getType(), ProofResponse.from(file).name());
    }

    public OwnerReviewResponse submit(Long userId, Long reviewId, ReviewSubmitDto dto) {
        OwnershipReview review = lockOwned(userId, reviewId);
        if (!review.getState().isEditable()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only a draft or a rejected review can be submitted");
        }
        if (review.getProofs().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Add proof that you own the yacht before submitting");
        }
        Yacht yacht = lockYacht(review.getYacht().getId());
        switch (review.getKind()) {
            case LISTING -> {
                requireOwnedListing(yacht, userId);
                List<String> missing = ownerYachtService.missing(yacht);
                if (!missing.isEmpty()) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "The listing is missing " + String.join(", ", missing));
                }
                yacht.setStatus(Status.PENDING);
            }
            case IDENTITY -> {
                requireOwnedListing(yacht, userId);
                if (review.getProposal() == null) throw new ResponseStatusException(HttpStatus.CONFLICT, "Propose the new name and model first");
            }
            case CLAIM -> requireClaimable(review, yacht);
        }
        review.setRevision(yacht.getRevision());
        review.setNote(dto == null ? null : dto.note());
        review.setState(ReviewState.PENDING);
        review.setSubmittedAt(LocalDateTime.now());
        review.record(ReviewAction.SUBMITTED, review.getOwner(), review.getSubmittedAt(), null);
        try {
            entityManager.flush();
        }
        catch (DataIntegrityViolationException | jakarta.persistence.PersistenceException e) {
            if (review.getKind() != ReviewKind.CLAIM) throw e;
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another claim of this yacht is waiting for review");
        }
        return OwnerReviewResponse.from(review);
    }

    public OwnerReviewResponse withdraw(Long userId, Long reviewId) {
        OwnershipReview review = lockOwned(userId, reviewId);
        if (!review.getState().isOpen()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The review is already decided");
        }
        if (review.getKind() == ReviewKind.LISTING) {
            if (review.getState() != ReviewState.PENDING) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Only a listing waiting for review can be withdrawn");
            }
            Yacht yacht = lockYacht(review.getYacht().getId());
            yacht.setStatus(Status.DRAFT);
            review.setState(ReviewState.DRAFT);
        }
        else {
            review.setState(review.getState() == ReviewState.PENDING ? ReviewState.DRAFT : ReviewState.WITHDRAWN);
        }
        review.record(ReviewAction.WITHDRAWN, review.getOwner(), LocalDateTime.now(), null);
        return OwnerReviewResponse.from(review);
    }

    @Transactional(readOnly = true)
    public List<AdminReviewTeaserResponse> queue(boolean decided) {
        Set<ReviewState> states = decided ? EnumSet.of(ReviewState.APPROVED, ReviewState.REJECTED) : EnumSet.of(ReviewState.PENDING);
        return reviews.findAllByStateInOrderBySubmittedAtAscIdAsc(states).stream().map(AdminReviewTeaserResponse::from).toList();
    }

    public AdminReviewResponse detail(Long reviewId, Locale locale) {
        OwnershipReview review = require(reviewId);
        Yacht yacht = review.getYacht();
        User owner = review.getOwner();
        User manager = yacht.getManager() == ListingManager.OWNER ? yacht.getUser() : null;
        AdminReviewResponse.ReviewClaim claim = null;
        if (review.getKind() == ReviewKind.CLAIM) {
            ProviderConnection connection = review.getGrant().getConnection();
            claim = new AdminReviewResponse.ReviewClaim(
                    review.getGrant().getId(),
                    connection.getProvider(),
                    connection.getName(),
                    review.getScope(),
                    review.getExternalKey(),
                    review.getProposal().name(),
                    review.getProposal().model(),
                    refs.findByConnectionIdAndKindAndScopeAndExternalKey(connection.getId(), ExternalRefKind.VESSEL, review.getScope(), review.getExternalKey())
                            .filter(ref -> ref.getVessel().getId().equals(yacht.getVessel().getId()))
                            .isPresent());
        }
        return new AdminReviewResponse(
                OwnerReviewResponse.from(review),
                owner.getId(),
                owner.getName(true),
                owner.getCredentials().findContactEmail().orElse(null),
                yacht.getManager(),
                manager == null ? null : manager.getId(),
                manager == null ? null : manager.getName(true),
                yacht.getStatus(),
                yacht.getRevision(),
                review.getRevision(),
                review.getKind() == ReviewKind.LISTING && review.getRevision() != null && !review.getRevision().equals(yacht.getRevision()),
                ownerYachtService.response(yacht, locale),
                claim,
                matches(review),
                conflicts(review)
        );
    }

    public AdminReviewResponse approve(Long reviewId, ReviewApproveDto dto, Long adminId, Locale locale) {
        OwnershipReview review = lockPending(reviewId);
        Yacht yacht = lockYacht(review.getYacht().getId());
        if (!yacht.getRevision().equals(dto.revision()) || review.getKind() == ReviewKind.LISTING && !yacht.getRevision().equals(review.getRevision())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The listing changed since it was submitted or loaded: reload it");
        }
        switch (review.getKind()) {
            case LISTING -> {
                requireOwnedListing(yacht, review.getOwner().getId());
                if (yacht.getStatus() != Status.PENDING) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "The listing is no longer waiting for review");
                }
                List<String> missing = ownerYachtService.missing(yacht);
                if (!missing.isEmpty()) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "The listing is missing " + String.join(", ", missing));
                }
                yacht.setStatus(Status.ACTIVE);
                yacht.setReview(null);
            }
            case IDENTITY -> {
                requireOwnedListing(yacht, review.getOwner().getId());
                if (yacht.getSpecsConnection() != null) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "The yacht's name and model now come from its provider: reject this proposal");
                }
                ReviewProposal proposal = review.getProposal();
                yacht.getVessel().setName(proposal.name());
                yacht.getVessel().setModel(ownerYachtService.model(new OwnerYachtService.Identity(proposal.name(), proposal.category(), proposal.builder(), proposal.model())));
            }
            case CLAIM -> {
                requireClaimable(review, yacht);
                if (reviews.findOpen(yacht.getId(), ReviewKind.LISTING).filter(open -> open.getState() == ReviewState.PENDING).isPresent()) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "The listing waits for its own review: decide that first");
                }
                ProviderConnection connection = review.getGrant().getConnection();
                listingService.attach(yacht, connection, review.getScope(), review.getExternalKey());
                boolean sync = review.getProposal().mode() == ImportMode.SYNC;
                yacht.setManager(ListingManager.OWNER);
                yacht.setUser(review.getOwner());
                yacht.setSpecsConnection(sync ? connection : null);
                yacht.setPresentationConnection(sync && Boolean.TRUE.equals(review.getProposal().presentation()) ? connection : null);
                boolean booksThroughGrant = sync && Boolean.TRUE.equals(review.getProposal().calendar());
                if (booksThroughGrant) {
                    listingService.switchBooking(yacht, connection);
                } else if (yacht.getBookingConnection() != null && yacht.getBookingConnection().getId().equals(connection.getId())) {
                    listingService.switchBooking(yacht, null);
                }
                if (!PUBLISHED.contains(yacht.getStatus()) && reviews.findOpen(yacht.getId(), ReviewKind.LISTING).isEmpty()) {
                    listing(review.getOwner(), yacht);
                }
            }
        }
        yacht.setRevision(yacht.getRevision() + 1);
        decide(review, ReviewState.APPROVED, ReviewAction.APPROVED, adminId, null);
        return detail(reviewId, locale);
    }

    public AdminReviewResponse reject(Long reviewId, ReviewRejectDto dto, Long adminId, Locale locale) {
        OwnershipReview review = lockPending(reviewId);
        if (review.getKind() == ReviewKind.LISTING) {
            lockYacht(review.getYacht().getId()).setStatus(Status.REJECTED);
        }
        decide(review, ReviewState.REJECTED, ReviewAction.REJECTED, adminId, dto.reason().trim());
        return detail(reviewId, locale);
    }

    private void decide(OwnershipReview review, ReviewState state, ReviewAction action, Long adminId, String reason) {
        User admin = users.getReferenceById(adminId);
        LocalDateTime now = LocalDateTime.now();
        review.setState(state);
        review.setReason(reason);
        review.setDecidedBy(admin);
        review.setDecidedAt(now);
        review.record(action, admin, now, reason);
        entityManager.flush();
    }

    private void requireClaimable(OwnershipReview review, Yacht yacht) {
        if (!Boolean.TRUE.equals(yacht.getCurrent()) || yacht.getStatus() == Status.DELETED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The yacht is no longer listed");
        }
        if (yacht.getManager() == ListingManager.OWNER && (yacht.getUser() == null || !yacht.getUser().getId().equals(review.getOwner().getId()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another owner manages this yacht: staff must settle it with them first");
        }
        ProviderGrant grant = review.getGrant();
        boolean modePermitted = review.getProposal().mode() == ImportMode.SYNC ? grant.permitsSync() : grant.permitsOnce();
        if (!grant.isUsable() || !grant.getOwner().getId().equals(review.getOwner().getId()) || !grant.covers(review.getScope(), review.getExternalKey()) || !modePermitted) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The provider access for this yacht is no longer granted");
        }
        if (Boolean.TRUE.equals(review.getProposal().presentation()) && !grant.isPresentation()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The provider access does not cover the yacht's photos and description");
        }
        if (review.getProposal().mode() == ImportMode.SYNC && Boolean.TRUE.equals(review.getProposal().calendar()) && !grant.permitsBooking()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The provider access does not cover bookings");
        }
    }

    private List<AdminReviewResponse.ReviewMatch> matches(OwnershipReview review) {
        Yacht yacht = review.getYacht();
        Vessel vessel = yacht.getVessel();
        String name = review.getKind() == ReviewKind.IDENTITY ? review.getProposal().name() : vessel.getName();
        if (name == null || name.isBlank()) return List.of();
        return entityManager.createQuery("select y from Yacht y where y.current = true and y.status <> :deleted and lower(y.vessel.name) = lower(:name) and y.id <> :id order by y.id", Yacht.class)
                .setParameter("deleted", Status.DELETED)
                .setParameter("name", name.trim())
                .setParameter("id", yacht.getId())
                .getResultList()
                .stream()
                .map(found -> {
                    YachtModel model = found.getVessel().getModel();
                    boolean sameModel = model != null && vessel.getModel() != null && model.getId().equals(vessel.getModel().getId());
                    return new AdminReviewResponse.ReviewMatch(
                            found.getId(),
                            found.getName(),
                            model == null ? null : model.getName(),
                            found.getStatus(),
                            found.getManager(),
                            found.getManager() == ListingManager.OWNER && found.getUser() != null ? found.getUser().getName(true) : null,
                            refs.findAllByVesselIdOrderById(found.getVessel().getId()).size(),
                            sameModel ? "same name and model" : "same name");
                })
                .toList();
    }

    private List<String> conflicts(OwnershipReview review) {
        List<String> conflicts = new ArrayList<>();
        Yacht yacht = review.getYacht();
        if (review.getKind() == ReviewKind.CLAIM && yacht.getManager() == ListingManager.OWNER
                && (yacht.getUser() == null || !yacht.getUser().getId().equals(review.getOwner().getId()))) {
            conflicts.add("Another owner manages this yacht");
        }
        reviews.findAllByYachtIdAndKindAndStateIn(yacht.getId(), ReviewKind.CLAIM, EnumSet.of(ReviewState.DRAFT, ReviewState.PENDING)).stream()
                .filter(other -> !other.getId().equals(review.getId()))
                .forEach(other -> conflicts.add("Claim " + other.getId() + " by " + other.getOwner().getName(true) + " is " + other.getState().name().toLowerCase(Locale.ROOT)));
        if (yacht.getReview() == ListingReview.SUSPECTED_DUPLICATE) {
            conflicts.add("The import matched another yacht by name and model");
        }
        return conflicts;
    }

    private void requireOwnedListing(Yacht yacht, Long userId) {
        if (!OwnerYachtService.isOwnedBy(yacht, userId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The owner no longer manages this listing");
        }
    }

    private OwnershipReview require(Long reviewId) {
        return reviews.findById(reviewId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private OwnershipReview requireOwned(Long userId, Long reviewId) {
        return reviews.findByIdAndOwnerId(reviewId, userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private OwnershipReview requireEditable(Long userId, Long reviewId) {
        OwnershipReview review = lockOwned(userId, reviewId);
        if (!review.getState().isEditable()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Proofs of a review waiting for a decision or decided cannot change");
        }
        return review;
    }

    private OwnershipReview lockOwned(Long userId, Long reviewId) {
        requireOwned(userId, reviewId);
        return reviews.findLockedById(reviewId).orElseThrow();
    }

    private OwnershipReview lockPending(Long reviewId) {
        OwnershipReview review = reviews.findLockedById(reviewId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (review.getState() != ReviewState.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The review is not waiting for a decision");
        }
        return review;
    }

    private Yacht lockYacht(Long yachtId) {
        vessels.lockById(yachts.findVesselId(yachtId).orElseThrow());
        Yacht yacht = yachts.findById(yachtId).orElseThrow();
        entityManager.refresh(yacht);
        return yacht;
    }
}
