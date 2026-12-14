package com.skippit.yacht;

import com.skippit.availability.Availability;
import com.skippit.availability.AvailabilityDate;
import com.skippit.availability.AvailabilityService;
import com.skippit.availability.TransformAvailability;
import com.skippit.booking.BookingRepository;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.Status;
import com.skippit.common.Translation;
import com.skippit.location.GeographyService;
import com.skippit.location.PlaceTree;
import com.skippit.provider.ExternalRefRepository;
import com.skippit.storage.ImageResponse;
import com.skippit.storage.MediaUrls;
import com.skippit.storage.SkippitFile;
import com.skippit.storage.SkippitFileRepository;
import com.skippit.storage.UploadFacade;
import com.skippit.storage.UploadType;
import com.skippit.user.User;
import com.skippit.user.UserFacade;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class OwnerYachtService {
    static final int MAX_RATE_DAYS = 731;
    private static final String TIME_ZONE = "Europe/Athens";
    private static final Set<Status> APPROVED = Set.of(Status.ACTIVE, Status.HIDDEN, Status.DISABLED);

    @PersistenceContext
    private EntityManager entityManager;

    private final YachtRepository yachts;
    private final VesselRepository vessels;
    private final YachtScheduleRepository schedules;
    private final VesselOccupancyRepository occupancies;
    private final OwnershipReviewRepository reviews;
    private final BookingRepository bookings;
    private final AvailabilityService availabilityService;
    private final GeographyService geographyService;
    private final YachtOffers yachtOffers;
    private final UserFacade userFacade;
    private final UploadFacade uploadFacade;
    private final SkippitFileRepository files;
    private final MediaUrls mediaUrls;
    private final ExternalRefRepository refs;
    private final TransactionTemplate transaction;

    public OwnerYachtService(
            YachtRepository yachts,
            VesselRepository vessels,
            YachtScheduleRepository schedules,
            VesselOccupancyRepository occupancies,
            OwnershipReviewRepository reviews,
            BookingRepository bookings,
            AvailabilityService availabilityService,
            GeographyService geographyService,
            YachtOffers yachtOffers,
            UserFacade userFacade,
            UploadFacade uploadFacade,
            SkippitFileRepository files,
            MediaUrls mediaUrls,
            ExternalRefRepository refs,
            TransactionTemplate transaction
    ) {
        this.yachts = yachts;
        this.vessels = vessels;
        this.schedules = schedules;
        this.occupancies = occupancies;
        this.reviews = reviews;
        this.bookings = bookings;
        this.availabilityService = availabilityService;
        this.geographyService = geographyService;
        this.yachtOffers = yachtOffers;
        this.userFacade = userFacade;
        this.uploadFacade = uploadFacade;
        this.files = files;
        this.mediaUrls = mediaUrls;
        this.refs = refs;
        this.transaction = transaction;
    }

    @Transactional(readOnly = true)
    public List<OwnerYachtTeaserResponse> list(Long userId) {
        return yachts.findAllByUserIdAndManagerAndCurrentTrueAndStatusNotOrderByIdDesc(userId, ListingManager.OWNER, Status.DELETED).stream()
                .map(yacht -> new OwnerYachtTeaserResponse(
                        yacht.getId(),
                        yacht.getName(),
                        yacht.getStatus(),
                        YachtPhotos.main(yacht, mediaUrls),
                        yacht.getPaused(),
                        yacht.isSellable(),
                        reviews.findFirstByYachtIdAndKindOrderByIdDesc(yacht.getId(), ReviewKind.LISTING).map(OwnershipReview::getState).orElse(null)))
                .toList();
    }

    @Transactional(readOnly = true)
    public OwnerYachtOptionsResponse options(Locale locale) {
        Comparator<OwnerYachtOptionsResponse.YachtOption> byName = Comparator.comparing(OwnerYachtOptionsResponse.YachtOption::name, String.CASE_INSENSITIVE_ORDER);
        return new OwnerYachtOptionsResponse(
                entityManager.createQuery("select c from YachtCategory c", YachtCategory.class).getResultList().stream()
                        .map(category -> new OwnerYachtOptionsResponse.YachtOption(category.getId(), category.getName().get(locale)))
                        .sorted(byName)
                        .toList(),
                entityManager.createQuery("select e from Equipment e left join fetch e.equipmentCategory", Equipment.class).getResultList().stream()
                        .map(item -> new OwnerYachtOptionsResponse.EquipmentOption(item.getId(), item.getName().get(locale),
                                item.getEquipmentCategory() == null ? null : item.getEquipmentCategory().getName().get(locale)))
                        .sorted(Comparator.comparing(OwnerYachtOptionsResponse.EquipmentOption::category, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                                .thenComparing(OwnerYachtOptionsResponse.EquipmentOption::name, String.CASE_INSENSITIVE_ORDER))
                        .toList(),
                entityManager.createQuery("select t from SailType t", SailType.class).getResultList().stream()
                        .map(type -> new OwnerYachtOptionsResponse.YachtOption(type.getId(), type.getName().get(locale)))
                        .sorted(byName)
                        .toList(),
                entityManager.createQuery("select t from SteeringType t", SteeringType.class).getResultList().stream()
                        .map(type -> new OwnerYachtOptionsResponse.YachtOption(type.getId(), type.getName().get(locale)))
                        .sorted(byName)
                        .toList());
    }

    public ListingRefResponse create(Long userId) {
        User owner = userFacade.convertToBusiness(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Vessel vessel = vessels.save(Vessel.builder().status(Status.ACTIVE).name("").build());
        Yacht yacht = yachts.save(Yacht.builder()
                .status(Status.DRAFT)
                .user(owner)
                .vessel(vessel)
                .current(true)
                .manager(ListingManager.OWNER)
                .charterType(CharterType.BAREBOAT)
                .bookingSourceVersion(1)
                .termsVersion(1)
                .revision(1)
                .build());
        availabilityService.save(TransformAvailability.get(null, yacht));
        reviews.save(OwnershipReview.builder().status(Status.ACTIVE).kind(ReviewKind.LISTING).state(ReviewState.DRAFT).owner(owner).yacht(yacht).build());
        return new ListingRefResponse(yacht.getId());
    }

    @Transactional(readOnly = true)
    public OwnerYachtResponse get(Long userId, Long id, Locale locale) {
        return response(requireOwned(userId, id), locale);
    }

    public OwnerYachtResponse saveDetails(Long userId, Long id, OwnerYachtDetailsDto dto, Locale locale) {
        Yacht yacht = requireEditable(userId, id);
        Vessel vessel = yacht.getVessel();
        Identity wanted = new Identity(dto.name().trim(), dto.category(), blankToNull(dto.builder()), blankToNull(dto.model()));
        if (!wanted.equals(Identity.of(vessel))) {
            if (yacht.getSpecsConnection() != null) throw synced(SourceGroup.SPECS);
            if (!identityEditable(yacht)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "The name and model of a published yacht change through a review");
            }
            vessel.setName(wanted.name());
            vessel.setModel(model(wanted));
        }
        List<VesselEquipment> equipment = equipment(dto.equipment());
        Specs specs = new Specs(dto.cabins(), dto.berths(), dto.wc(), dto.draught(), dto.enginePower(), dto.fuelTank(), dto.waterTank(),
                dto.sailType(), dto.steeringType(), dto.maxPersons(), equipmentKeys(equipment));
        if (!specs.equals(Specs.of(yacht))) {
            if (yacht.getSpecsConnection() != null) throw synced(SourceGroup.SPECS);
            vessel.setCabins(dto.cabins());
            vessel.setBerths(dto.berths());
            vessel.setWc(dto.wc());
            vessel.setDraught(dto.draught());
            vessel.setEnginePower(dto.enginePower());
            vessel.setFuelTank(dto.fuelTank());
            vessel.setWaterTank(dto.waterTank());
            vessel.setSailType(find(SailType.class, dto.sailType()));
            vessel.setSteeringType(find(SteeringType.class, dto.steeringType()));
            vessel.getEquipment().clear();
            vessel.getEquipment().addAll(equipment);
            yacht.setMaxPersons(dto.maxPersons());
        }
        Translation description = description(dto.descriptionEn(), dto.descriptionEl());
        if (!sameDescription(description, yacht.getDescription())) {
            if (yacht.getPresentationConnection() != null) throw synced(SourceGroup.PRESENTATION);
            yacht.setDescription(description);
        }
        if (dto.charterType() != yacht.getCharterType()) {
            if (yacht.getBookingConnection() != null) throw synced(SourceGroup.BOOKING);
            yacht.setCharterType(dto.charterType());
            yacht.setTermsVersion(yacht.getTermsVersion() + 1);
        }
        return changed(yacht, locale, "description", "maxPersons");
    }

    public OwnerYachtResponse saveSchedules(Long userId, Long id, List<OwnerScheduleDto> dtos, Locale locale) {
        Yacht yacht = requireBookingEditable(userId, id);
        PlaceTree tree = geographyService.tree();
        List<OwnerScheduleDto> sorted = dtos.stream()
                .sorted(Comparator.comparing(OwnerScheduleDto::validFrom, Comparator.nullsFirst(Comparator.naturalOrder())))
                .toList();
        LocalDate previousEnd = null;
        for (int i = 0; i < sorted.size(); i++) {
            OwnerScheduleDto dto = sorted.get(i);
            if (dto.validFrom() != null && dto.validTo() != null && !dto.validFrom().isBefore(dto.validTo())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A departure period must end after it starts");
            }
            boolean overlaps = i > 0 && (previousEnd == null || dto.validFrom() == null || dto.validFrom().isBefore(previousEnd));
            if (overlaps) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Departure periods must not overlap");
            }
            if (dto.weeklyRates() && dto.minNights() != null && dto.minNights() % YachtOffers.WEEK != 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A weekly departure lasts whole weeks");
            }
            previousEnd = dto.validTo();
        }
        List<YachtSchedule> periods = yacht.getSchedules();
        schedules.deleteAll(periods);
        periods.clear();
        entityManager.flush();
        for (OwnerScheduleDto dto : sorted) {
            var point = geographyService.requireOpenPoint(tree, dto.departure());
            periods.add(schedules.save(YachtSchedule.builder()
                    .status(Status.ACTIVE)
                    .yacht(yacht)
                    .timeZone(TIME_ZONE)
                    .validFrom(dto.validFrom())
                    .validTo(dto.validTo())
                    .departure(point)
                    .returnPoint(point)
                    .checkInTime(dto.checkInTime())
                    .checkOutTime(dto.checkOutTime())
                    .checkInDays(new HashSet<>(dto.checkInDays()))
                    .checkOutDays(new HashSet<>(dto.checkOutDays()))
                    .minNights(dto.minNights())
                    .weeklyRates(dto.weeklyRates())
                    .build()));
        }
        yacht.setTermsVersion(yacht.getTermsVersion() + 1);
        return changed(yacht, locale, "departures", "trip");
    }

    public OwnerYachtResponse saveRates(Long userId, Long id, OwnerRatesDto dto, Locale locale) {
        Yacht yacht = requireBookingEditable(userId, id);
        requireRange(dto.from(), dto.to().plusDays(1));
        Availability availability = availability(yacht);
        Map<LocalDate, AvailabilityDate> stored = availability.getDates().stream()
                .collect(Collectors.toMap(AvailabilityDate::getDate, Function.identity(), (kept, duplicate) -> kept));
        availabilityService.saveDates(DateUtils.getDateRangeInclusive(dto.from(), dto.to()).stream()
                .map(day -> {
                    AvailabilityDate date = Optional.ofNullable(stored.get(day))
                            .orElseGet(() -> AvailabilityDate.builder().availability(availability).date(day).build());
                    date.setAmount(dto.amount());
                    date.setDiscount(0);
                    return date;
                })
                .toList());
        yacht.setTermsVersion(yacht.getTermsVersion() + 1);
        entityManager.flush();
        entityManager.refresh(availability);
        return changed(yacht, locale);
    }

    public OwnerYachtResponse deleteRates(Long userId, Long id, LocalDate from, LocalDate to, Locale locale) {
        Yacht yacht = requireBookingEditable(userId, id);
        requireRange(from, to.plusDays(1));
        availabilityService.deleteDates(yacht.getId(), from, to);
        yacht.setTermsVersion(yacht.getTermsVersion() + 1);
        entityManager.flush();
        entityManager.refresh(availability(yacht));
        return changed(yacht, locale, "rates");
    }

    public OwnerYachtResponse saveLimits(Long userId, Long id, OwnerLimitsDto dto, Locale locale) {
        Yacht yacht = requireBookingEditable(userId, id);
        if (dto.minDays() != null && dto.maxDays() != null && dto.minDays() > dto.maxDays()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The shortest trip is longer than the longest");
        }
        Availability availability = availability(yacht);
        availability.setMinDays(dto.minDays());
        availability.setMaxDays(dto.maxDays());
        availability.setRequireApproval(true);
        yacht.setTermsVersion(yacht.getTermsVersion() + 1);
        return changed(yacht, locale, "trip");
    }

    public OwnerYachtResponse addBlock(Long userId, Long id, OwnerBlockDto dto, Locale locale) {
        Yacht yacht = requireBookingEditable(userId, id);
        requireRange(dto.from(), dto.to().plusDays(1));
        occupancies.save(VesselOccupancy.builder()
                .vessel(yacht.getVessel())
                .from(dto.from())
                .to(dto.to().plusDays(1))
                .kind(LOCAL_BLOCK)
                .retrievedAt(LocalDateTime.now())
                .build());
        return changed(yacht, locale);
    }

    public OwnerYachtResponse deleteBlock(Long userId, Long id, Long blockId, Locale locale) {
        Yacht yacht = requireBookingEditable(userId, id);
        VesselOccupancy block = occupancies.findById(blockId)
                .filter(found -> found.getConnection() == null && LOCAL_BLOCK.equals(found.getKind()) && found.getVessel().getId().equals(yacht.getVessel().getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        occupancies.delete(block);
        return changed(yacht, locale);
    }

    static final String LOCAL_BLOCK = "OWNER_BLOCK";

    @Transactional(propagation = Propagation.NEVER)
    public OwnerYachtResponse addPhoto(Long userId, Long id, MultipartFile file, Locale locale) throws IOException {
        if (file == null || file.isEmpty() || !SkippitFile.getImagesTypes().contains(SkippitFile.ContentType.get(file.getContentType()))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A photo is a JPEG or PNG image");
        }
        transaction.executeWithoutResult(status -> requirePresentationEditable(userId, id));
        SkippitFile uploaded = uploadFacade.upload(id, UploadType.GALLERY, file, null);
        try {
            return transaction.execute(status -> {
                Yacht yacht = requirePresentationEditable(userId, id);
                SkippitFile photo = files.findById(uploaded.getId()).orElseThrow();
                photo.setPosition(uploadedPhotos(yacht).stream().map(SkippitFile::getPosition).filter(Objects::nonNull).max(Integer::compare).orElse(0) + 1);
                return changed(yacht, locale);
            });
        } catch (RuntimeException failure) {
            transaction.executeWithoutResult(status -> files.deleteById(uploaded.getId()));
            throw failure;
        }
    }

    public OwnerYachtResponse orderPhotos(Long userId, Long id, OwnerPhotoOrderDto dto, Locale locale) {
        Yacht yacht = requirePresentationEditable(userId, id);
        Map<Long, SkippitFile> uploaded = uploadedPhotos(yacht).stream().collect(Collectors.toMap(SkippitFile::getId, Function.identity()));
        if (!new HashSet<>(dto.photos()).equals(uploaded.keySet()) || dto.photos().size() != uploaded.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order every uploaded photo of the yacht once");
        }
        for (int position = 0; position < dto.photos().size(); position++) {
            uploaded.get(dto.photos().get(position)).setPosition(position + 1);
        }
        return changed(yacht, locale);
    }

    public OwnerYachtResponse deletePhoto(Long userId, Long id, Long photoId, Locale locale) {
        Yacht yacht = requirePresentationEditable(userId, id);
        SkippitFile photo = uploadedPhotos(yacht).stream().filter(file -> file.getId().equals(photoId)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        yacht.getFiles().remove(photo);
        files.delete(photo);
        return changed(yacht, locale, "photos");
    }

    public OwnerYachtResponse deleteRemotePhoto(Long userId, Long id, String src, Locale locale) {
        Yacht yacht = requirePresentationEditable(userId, id);
        List<YachtImage> kept = yacht.getImages().stream().filter(image -> !image.getSrc().equals(src)).toList();
        if (kept.size() == yacht.getImages().size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        yacht.setImages(new ArrayList<>(kept));
        if (src.equals(yacht.getMainImage())) {
            yacht.setMainImage(kept.isEmpty() ? null : kept.getFirst().getSrc());
        }
        return changed(yacht, locale, "photos");
    }

    public OwnerYachtResponse changeStatus(Long userId, Long id, Status status, Locale locale) {
        Yacht yacht = requireOwnedLocked(userId, id);
        if (status != Status.ACTIVE && status != Status.HIDDEN || yacht.getStatus() != Status.ACTIVE && yacht.getStatus() != Status.HIDDEN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only an approved listing that staff have not suspended can be shown or hidden");
        }
        if (status == Status.ACTIVE) {
            List<String> missing = missing(yacht);
            if (!missing.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "The listing is missing " + String.join(", ", missing));
            }
        }
        yacht.setStatus(status);
        return response(yacht, locale);
    }

    public void delete(Long userId, Long id) {
        Yacht yacht = requireOwnedLocked(userId, id);
        if (yacht.getStatus() != Status.DRAFT && yacht.getStatus() != Status.REJECTED || bookings.existsByVesselId(yacht.getVessel().getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only an unpublished draft without bookings can be deleted");
        }
        reviews.findAllByYachtIdAndKindAndStateIn(yacht.getId(), ReviewKind.LISTING, EnumSet.of(ReviewState.DRAFT, ReviewState.PENDING, ReviewState.REJECTED))
                .forEach(review -> review.setState(ReviewState.WITHDRAWN));
        reviews.findAllByYachtIdAndKindAndStateIn(yacht.getId(), ReviewKind.IDENTITY, EnumSet.of(ReviewState.DRAFT, ReviewState.PENDING, ReviewState.REJECTED))
                .forEach(review -> review.setState(ReviewState.WITHDRAWN));
        yacht.setStatus(Status.DELETED);
        yacht.setCurrent(false);
        yacht.getVessel().setStatus(Status.DELETED);
        refs.deleteAll(refs.findAllByVesselIdOrderById(yacht.getVessel().getId()));
    }

    public OwnerReviewSummaryResponse proposeIdentity(Long userId, Long id, OwnerIdentityDto dto) {
        Yacht yacht = requireOwnedLocked(userId, id);
        if (identityEditable(yacht)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Edit the name and model of an unpublished listing directly");
        }
        if (yacht.getSpecsConnection() != null) throw synced(SourceGroup.SPECS);
        find(YachtCategory.class, dto.category());
        OwnershipReview review = reviews.findOpen(yacht.getId(), ReviewKind.IDENTITY)
                .orElseGet(() -> OwnershipReview.builder().status(Status.ACTIVE).kind(ReviewKind.IDENTITY).state(ReviewState.DRAFT).owner(yacht.getUser()).yacht(yacht).build());
        if (review.getState() == ReviewState.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Withdraw the change waiting for review before proposing another");
        }
        review.setProposal(ReviewProposal.identity(dto.name().trim(), dto.category(), dto.builder().trim(), dto.model().trim()));
        return OwnerReviewSummaryResponse.from(reviews.save(review));
    }

    public List<String> missing(Yacht yacht) {
        List<String> missing = new ArrayList<>();
        Vessel vessel = yacht.getVessel();
        if (vessel.getName() == null || vessel.getName().isBlank()) missing.add("name");
        if (vessel.getModel() == null || vessel.getModel().getCategory() == null) missing.add("category");
        if (yacht.getMaxPersons() == null) missing.add("maxPersons");
        if (yacht.getPresentationConnection() == null && (yacht.getDescription() == null || isBlank(yacht.getDescription().getTextEN()))) missing.add("description");
        if (YachtPhotos.all(yacht, mediaUrls).isEmpty()) missing.add("photos");
        if (yacht.getSchedules().isEmpty()) missing.add("departures");
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        if (yacht.getAvailability() == null || yacht.getAvailability().getDates().stream().noneMatch(date -> !date.getDate().isBefore(today))) missing.add("rates");
        else if (yacht.getBookingConnection() == null && !yacht.getSchedules().isEmpty() && yachtOffers.upcoming(yacht, geographyService.tree()).isEmpty()) missing.add("trip");
        return missing;
    }

    public boolean identityEditable(Yacht yacht) {
        return !APPROVED.contains(yacht.getStatus());
    }

    @Transactional(readOnly = true)
    public YachtDetailsResponse preview(Long userId, Long id, Locale locale) {
        Yacht yacht = requireOwned(userId, id);
        PlaceTree tree = geographyService.tree();
        List<YachtDepartureResponse> departures = yacht.getSchedules().stream()
                .filter(period -> tree.place(period.getDeparture().getId()).isPresent())
                .map(period -> YachtDepartureResponse.from(period, tree, locale))
                .toList();
        return YachtDetailsResponse.from(yacht, departures, List.of(), mediaUrls, locale);
    }

    public Yacht requireOwned(Long userId, Long id) {
        return yachts.findById(id)
                .filter(yacht -> isOwnedBy(yacht, userId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Yacht requireOwnedLocked(Long userId, Long id) {
        Yacht yacht = requireOwned(userId, id);
        vessels.lockById(yacht.getVessel().getId());
        entityManager.refresh(yacht);
        if (!isOwnedBy(yacht, userId)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return yacht;
    }

    public static boolean isOwnedBy(Yacht yacht, Long userId) {
        return yacht.getManager() == ListingManager.OWNER && Boolean.TRUE.equals(yacht.getCurrent()) && yacht.getStatus() != Status.DELETED
                && yacht.getUser() != null && yacht.getUser().getId().equals(userId);
    }

    public OwnerYachtResponse response(Yacht yacht, Locale locale) {
        Vessel vessel = yacht.getVessel();
        PlaceTree tree = geographyService.tree();
        YachtModel model = vessel.getModel();
        return new OwnerYachtResponse(
                yacht.getId(),
                yacht.getStatus(),
                yacht.getRevision(),
                vessel.getName(),
                model == null || model.getCategory() == null ? null : model.getCategory().getId(),
                model == null || model.getBuilder() == null ? null : model.getBuilder().getName(),
                model == null ? null : model.getName(),
                vessel.getCabins(),
                vessel.getBerths(),
                vessel.getWc(),
                vessel.getDraught(),
                vessel.getEnginePower(),
                vessel.getFuelTank(),
                vessel.getWaterTank(),
                vessel.getSailType() == null ? null : vessel.getSailType().getId(),
                vessel.getSteeringType() == null ? null : vessel.getSteeringType().getId(),
                yacht.getMaxPersons(),
                yacht.getCharterType(),
                yacht.getDescription() == null ? null : yacht.getDescription().getTextEN(),
                yacht.getDescription() == null ? null : yacht.getDescription().getTextEL(),
                vessel.getEquipment().stream().map(item -> new OwnerYachtResponse.OwnerYachtEquipment(item.getEquipment().getId(), item.getQuantity())).toList(),
                photos(yacht),
                yacht.getSchedules().stream().map(period -> new OwnerYachtResponse.OwnerYachtSchedule(
                        period.getValidFrom(),
                        period.getValidTo(),
                        tree.response(period.getDeparture(), locale),
                        period.getCheckInTime(),
                        period.getCheckOutTime(),
                        period.getCheckInDays(),
                        period.getCheckOutDays(),
                        period.getMinNights(),
                        period.isWeeklyRates())).toList(),
                rates(yacht.getAvailability()),
                yacht.getAvailability() == null ? null : yacht.getAvailability().getMinDays(),
                yacht.getAvailability() == null ? null : yacht.getAvailability().getMaxDays(),
                occupancies.findOfVesselEndingAfter(vessel.getId(), DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS)).stream()
                        .filter(block -> block.getConnection() == null && LOCAL_BLOCK.equals(block.getKind()))
                        .map(block -> new OwnerYachtResponse.OwnerYachtBlock(block.getId(), block.getFrom(), block.getTo().minusDays(1)))
                        .toList(),
                List.of(
                        ListingSourceResponse.of(SourceGroup.SPECS, yacht.getSpecsConnection()),
                        ListingSourceResponse.of(SourceGroup.PRESENTATION, yacht.getPresentationConnection()),
                        ListingSourceResponse.of(SourceGroup.BOOKING, yacht.getBookingConnection())),
                identityEditable(yacht) && yacht.getSpecsConnection() == null,
                yacht.getPaused(),
                yacht.getReview(),
                yacht.isSellable(),
                missing(yacht),
                reviews.findFirstByYachtIdAndKindOrderByIdDesc(yacht.getId(), ReviewKind.LISTING).map(OwnerReviewSummaryResponse::from).orElse(null),
                reviews.findOpen(yacht.getId(), ReviewKind.IDENTITY).map(OwnerReviewSummaryResponse::from).orElse(null)
        );
    }

    private OwnerYachtResponse changed(Yacht yacht, Locale locale, String... keptOnSale) {
        yacht.setRevision(yacht.getRevision() + 1);
        entityManager.flush();
        if (yacht.getStatus() == Status.ACTIVE) {
            List<String> missing = missing(yacht);
            for (String part : keptOnSale) {
                if (missing.contains(part)) throw new ResponseStatusException(HttpStatus.CONFLICT, "A listing on sale needs its " + part + ": hide it first");
            }
        }
        return response(yacht, locale);
    }

    private Yacht requireEditable(Long userId, Long id) {
        Yacht yacht = requireOwnedLocked(userId, id);
        if (reviews.findOpen(yacht.getId(), ReviewKind.LISTING).filter(review -> review.getState() == ReviewState.PENDING).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The listing is waiting for review: withdraw it to make changes");
        }
        return yacht;
    }

    private Yacht requireBookingEditable(Long userId, Long id) {
        Yacht yacht = requireEditable(userId, id);
        if (yacht.getBookingConnection() != null) throw synced(SourceGroup.BOOKING);
        return yacht;
    }

    private Yacht requirePresentationEditable(Long userId, Long id) {
        Yacht yacht = requireEditable(userId, id);
        if (yacht.getPresentationConnection() != null) throw synced(SourceGroup.PRESENTATION);
        return yacht;
    }

    private static ResponseStatusException synced(SourceGroup group) {
        return new ResponseStatusException(HttpStatus.CONFLICT, "listing.source." + group.name().toLowerCase(Locale.ROOT) + ".synced");
    }

    private Availability availability(Yacht yacht) {
        return availabilityService.findByProductId(yacht.getId())
                .orElseGet(() -> availabilityService.save(TransformAvailability.get(null, yacht)));
    }

    private static void requireRange(LocalDate from, LocalDate to) {
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        if (!from.isBefore(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The period must end after it starts");
        }
        if (from.isBefore(today)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The period must not start in the past");
        }
        if (ChronoUnit.DAYS.between(from, to) > MAX_RATE_DAYS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Change at most " + MAX_RATE_DAYS + " days at once");
        }
    }

    private List<SkippitFile> uploadedPhotos(Yacht yacht) {
        return yacht.getFiles().stream().filter(file -> file.getUploadType() == UploadType.GALLERY).toList();
    }

    private List<OwnerYachtResponse.OwnerYachtPhoto> photos(Yacht yacht) {
        List<OwnerYachtResponse.OwnerYachtPhoto> photos = new ArrayList<>();
        YachtPhotos.uploaded(yacht).forEach(file -> photos.add(new OwnerYachtResponse.OwnerYachtPhoto(file.getId(), ImageResponse.from(file, mediaUrls), false)));
        yacht.getImages().forEach(image -> photos.add(new OwnerYachtResponse.OwnerYachtPhoto(null, ImageResponse.remote(image.getSrc()), true)));
        return photos;
    }

    private static List<OwnerYachtResponse.OwnerYachtRate> rates(Availability availability) {
        if (availability == null) return List.of();
        List<OwnerYachtResponse.OwnerYachtRate> rates = new ArrayList<>();
        availability.getDates().stream().sorted(Comparator.comparing(AvailabilityDate::getDate)).forEach(date -> {
            OwnerYachtResponse.OwnerYachtRate last = rates.isEmpty() ? null : rates.getLast();
            if (last != null && last.to().plusDays(1).equals(date.getDate()) && last.amount().equals(date.getAmount())) {
                rates.set(rates.size() - 1, new OwnerYachtResponse.OwnerYachtRate(last.from(), date.getDate(), last.amount()));
            }
            else {
                rates.add(new OwnerYachtResponse.OwnerYachtRate(date.getDate(), date.getDate(), date.getAmount()));
            }
        });
        return rates;
    }

    YachtModel model(Identity identity) {
        if (identity.category() == null) {
            if (identity.builder() != null || identity.model() != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose the boat type of the builder and model");
            }
            return null;
        }
        YachtCategory category = find(YachtCategory.class, identity.category());
        if (identity.builder() == null || identity.model() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A boat type needs its builder and model");
        }
        return entityManager.createQuery("select m from YachtModel m where lower(m.name) = lower(:name) and m.category = :category and lower(m.builder.name) = lower(:builder) order by m.id", YachtModel.class)
                .setParameter("name", identity.model())
                .setParameter("category", category)
                .setParameter("builder", identity.builder())
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .orElseGet(() -> {
                    YachtBuilder builder = entityManager.createQuery("select b from YachtBuilder b where lower(b.name) = lower(:name) order by b.id", YachtBuilder.class)
                            .setParameter("name", identity.builder())
                            .setMaxResults(1)
                            .getResultStream()
                            .findFirst()
                            .orElseGet(() -> {
                                YachtBuilder created = YachtBuilder.builder().status(Status.ACTIVE).name(identity.builder()).build();
                                entityManager.persist(created);
                                return created;
                            });
                    YachtModel created = YachtModel.builder().status(Status.ACTIVE).name(identity.model()).category(category).builder(builder).build();
                    entityManager.persist(created);
                    return created;
                });
    }

    private List<VesselEquipment> equipment(List<OwnerYachtDetailsDto.OwnerEquipmentDto> requested) {
        List<OwnerYachtDetailsDto.OwnerEquipmentDto> items = Objects.requireNonNullElse(requested, List.of());
        if (items.stream().map(OwnerYachtDetailsDto.OwnerEquipmentDto::id).distinct().count() < items.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The same equipment is listed twice");
        }
        return items.stream().map(item -> new VesselEquipment(find(Equipment.class, item.id()), item.quantity())).toList();
    }

    private static Set<List<Object>> equipmentKeys(List<VesselEquipment> equipment) {
        return equipment.stream().map(item -> Arrays.<Object>asList(item.getEquipment().getId(), item.getQuantity())).collect(Collectors.toSet());
    }

    private <T> T find(Class<T> type, Long id) {
        if (id == null) return null;
        return Optional.ofNullable(entityManager.find(type, id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown " + type.getSimpleName() + " " + id));
    }

    private static Translation description(String english, String greek) {
        if (isBlank(english) && isBlank(greek)) return null;
        return Translation.builder().textEN(blankToNull(english)).textEL(blankToNull(greek)).build();
    }

    private static boolean sameDescription(Translation a, Translation b) {
        return Objects.equals(a == null ? null : a.getTextEN(), b == null ? null : blankToNull(b.getTextEN()))
                && Objects.equals(a == null ? null : a.getTextEL(), b == null ? null : blankToNull(b.getTextEL()));
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }

    private static String blankToNull(String text) {
        return isBlank(text) ? null : text.trim();
    }

    record Identity(String name, Long category, String builder, String model) {
        static Identity of(Vessel vessel) {
            YachtModel model = vessel.getModel();
            return new Identity(
                    blankToNull(vessel.getName()),
                    model == null || model.getCategory() == null ? null : model.getCategory().getId(),
                    model == null || model.getBuilder() == null ? null : blankToNull(model.getBuilder().getName()),
                    model == null ? null : blankToNull(model.getName()));
        }
    }

    private record Specs(Integer cabins, Integer berths, Integer wc, Float draught, Float enginePower, Integer fuelTank, Integer waterTank,
                         Long sailType, Long steeringType, Integer maxPersons, Set<List<Object>> equipment) {
        static Specs of(Yacht yacht) {
            Vessel vessel = yacht.getVessel();
            return new Specs(vessel.getCabins(), vessel.getBerths(), vessel.getWc(), vessel.getDraught(), vessel.getEnginePower(),
                    vessel.getFuelTank(), vessel.getWaterTank(),
                    vessel.getSailType() == null ? null : vessel.getSailType().getId(),
                    vessel.getSteeringType() == null ? null : vessel.getSteeringType().getId(),
                    yacht.getMaxPersons(), equipmentKeys(vessel.getEquipment()));
        }
    }
}
