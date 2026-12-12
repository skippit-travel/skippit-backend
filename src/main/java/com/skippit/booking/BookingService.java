package com.skippit.booking;

import com.skippit.availability.Availability;
import com.skippit.availability.AvailabilityDate;
import com.skippit.availability.AvailabilityService;
import com.skippit.availability.GenericAvailabilityService;
import com.skippit.common.AbstractService;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.ListUtils;
import com.skippit.common.PageFilters;
import com.skippit.common.RepositoryUtils;
import com.skippit.common.Status;
import com.skippit.email.EmailFacade;
import com.skippit.email.Recipient;
import com.skippit.location.GeoRef;
import com.skippit.location.GeographyService;
import com.skippit.location.Place;
import com.skippit.location.PlaceResponse;
import com.skippit.location.PlaceTree;
import com.skippit.messaging.Conversation;
import com.skippit.messaging.MessagingFacade;
import com.skippit.nausys.NausysBookingService;
import com.skippit.nausys.NausysReservation;
import com.skippit.nausys.NausysReservationService;
import com.skippit.nausys.NssCharterCompany;
import com.skippit.nausys.NssCharterCompanyService;
import com.skippit.payment.PaymentGateway;
import com.skippit.payment.PaymentGatewayException;
import com.skippit.product.Product;
import com.skippit.product.ProductService;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.product.ProductType;
import com.skippit.push.PushNotifier;
import com.skippit.review.ReviewRepository;
import com.skippit.security.model.AuthUser;
import com.skippit.settings.SkippitSettings;
import com.skippit.skipper.CrewType;
import com.skippit.skipper.Skipper;
import com.skippit.settings.SkippitSettingsService;
import com.skippit.storage.MediaUrls;
import com.skippit.user.User;
import com.skippit.user.UserService;
import com.skippit.yacht.Yacht;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class BookingService extends AbstractService<Booking, BookingRepository> {
    // an expiry noticed later than this stays silent: the first run after a deploy or an outage would announce long-dead requests
    private static final Duration MAX_ANNOUNCED_EXPIRY_DELAY = Duration.ofDays(1);

    private final Logger logger = LoggerFactory.getLogger(BookingService.class);

    private final Validator validator;
    private final PaymentGateway paymentGateway;
    private final MediaUrls mediaUrls;
    private final EmailFacade emailFacade;
    private final ProductService productService;
    private final MessagingFacade messagingFacade;
    private final GeographyService geographyService;
    private final AvailabilityService availabilityService;
    private final SkippitSettingsService skippitSettingsService;
    private final GenericAvailabilityService genericAvailabilityService;
    private final PushNotifier pushNotifier;
    private final UserService userService;
    private final ReviewRepository reviewRepository;
    private final NssCharterCompanyService nssCharterCompanyService;
    private final NausysReservationService nausysReservationService;
    private final NausysBookingService nausysBookingService;
    private final TransactionTemplate newTransaction;

    public BookingService(
            BookingRepository repo,
            Validator validator,
            PaymentGateway paymentGateway,
            MediaUrls mediaUrls,
            EmailFacade emailFacade,
            ProductService productService,
            MessagingFacade messagingFacade,
            GeographyService geographyService,
            AvailabilityService availabilityService,
            SkippitSettingsService skippitSettingsService,
            GenericAvailabilityService genericAvailabilityService,
            PushNotifier pushNotifier,
            UserService userService,
            ReviewRepository reviewRepository,
            NssCharterCompanyService nssCharterCompanyService,
            NausysReservationService nausysReservationService,
            NausysBookingService nausysBookingService,
            PlatformTransactionManager transactionManager
    ) {
        super(repo);
        this.validator = validator;
        this.paymentGateway = paymentGateway;
        this.mediaUrls = mediaUrls;
        this.emailFacade = emailFacade;
        this.productService = productService;
        this.messagingFacade = messagingFacade;
        this.geographyService = geographyService;
        this.availabilityService = availabilityService;
        this.skippitSettingsService = skippitSettingsService;
        this.genericAvailabilityService = genericAvailabilityService;
        this.pushNotifier = pushNotifier;
        this.userService = userService;
        this.reviewRepository = reviewRepository;
        this.nssCharterCompanyService = nssCharterCompanyService;
        this.nausysReservationService = nausysReservationService;
        this.nausysBookingService = nausysBookingService;
        this.newTransaction = new TransactionTemplate(transactionManager);
        this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> findForUser(Long userId, Pageable pageable) {
        return repo.findAllByUserId(userId, pageable)
                .map(booking -> BookingResponse.from(booking, mediaUrls));
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> findForUser(Long userId, PageFilters pageFilters, String quickFilter, String @Nullable [] sort) {
        LocalDate now = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        Specification<Booking> specs = BookingsSpecs.forProductUser(userId);
        if ("pending".equals(quickFilter)) {
            specs = specs.and(BookingsSpecs.pendingApproval(now));
        }
        else if ("current".equals(quickFilter)) {
            specs = specs.and(BookingsSpecs.current(now));
        }
        else if ("upcoming".equals(quickFilter)) {
            specs = specs.and(BookingsSpecs.upcoming(now));
        }

        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort, "insertedAt"));
        return repo
                .findAll(specs, pageable)
                .map(mediaItem -> BookingResponse.from(mediaItem, mediaUrls));
    }

    @Transactional(readOnly = true)
    public List<AdminBookingResponse> findAllForAdmin() {
        Map<String, NssCharterCompany> charterCompanies = nssCharterCompanyService.findAll()
                .stream()
                .collect(Collectors.toMap(company -> company.getId().toString(), Function.identity()));
        Map<Long, NausysReservation> nausysReservations = nausysReservationService.findAll()
                .stream()
                .collect(Collectors.toMap(NausysReservation::getBookingId, Function.identity()));
        return repo.findAll()
                .stream()
                .map(booking -> AdminBookingResponse.from(
                        booking,
                        charterCompanies,
                        nausysBookingService.books(booking),
                        nausysReservations.get(booking.getId())
                ))
                .toList();
    }

    public Optional<Booking> findLockedForCustomer(Long id, Long userId) {
        return repo.findLockedByIdAndUserId(id, userId);
    }

    public Optional<Booking> findByIdAndProductUser(Long orderId, Long productUserId) {
        return repo.findByIdAndProductUserId(orderId, productUserId);
    }

    @Transactional(readOnly = true)
    public Optional<BookingDetailsResponse> findDetailsByIdAndProductUser(Long id, Long productUserId, Locale locale) {
        return repo.findByIdAndProductUserId(id, productUserId)
                .map(booking -> toDetails(booking, locale));
    }

    @Transactional(readOnly = true)
    public Optional<BookingDetailsResponse> findDetailsForUser(Long id, Long userId, Locale locale) {
        return repo.findOneByIdAndUserId(id, userId)
                .map(booking -> toDetails(booking, locale));
    }

    private BookingDetailsResponse toDetails(Booking booking, Locale locale) {
        PlaceResponse departure = booking.getDeparture() == null ? null : geographyService.tree().response(booking.getDeparture().getId(), locale);
        return BookingDetailsResponse.from(booking, departure, reviewRepository.findByBookingId(booking.getId()).orElse(null), mediaUrls);
    }

    public Offer createOffer(Long productId, List<LocalDate> dates) {
        return Offer.forDates(dates, genericAvailabilityService.check(productId, dates), skippitSettingsService.settings());
    }

    public BookingOverviewResponse overview(Long productId, LocalDate from, LocalDate to, Integer guests, String departure, Locale locale) {
        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(from, to);
        Product product = productService.getAvailableProductForDates(productId, dates);
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        SkippitSettings settings = skippitSettingsService.settings();
        var productDto = ProductTeaserResponse.from(product, mediaUrls);
        var offer = createOffer(productId, dates);
        var cancellation = cancellation(from, settings);
        PlaceTree tree = geographyService.tree();
        PlaceResponse location = product instanceof Skipper && departure == null
                ? null
                : tree.response(departureFor(product, departure, tree), locale);

        return new BookingOverviewResponse(
                productDto,
                OfferResponse.from(offer),
                CancellationResponse.from(cancellation),
                new OverviewParams(from, Collections.max(dates).plusDays(1), guests, location),
                isHighSeason(from, settings),
                product.getAvailability().getRequireApproval()
        );
    }

    public CreatedBookingResponse create(AuthUser authUser, CreateBookingDto dto) {
        Booking booking = request(authUser, dto, false);
        Boolean skipPayment = skippitSettingsService.settings().getSkipPayment();
        if (!booking.isInstant()) {
            emailAfterCommit(booking.getUser(), emailFacade::sendBookingRequestUser);
            announceRequest(booking);
        }
        else if (Boolean.TRUE.equals(skipPayment)) {
            confirmInstant(booking);
        }
        return new CreatedBookingResponse(
                booking.getId(),
                skipPayment,
                booking.getProduct().getAvailability().getRequireApproval()
        );
    }

    public CreatedTripResponse createTrip(AuthUser authUser, CreateTripDto dto) {
        // in the same order for every trip, so two trips for the same products cannot wait for each other
        Stream.of(dto.yacht(), dto.skipper()).sorted().forEach(productService::lockForBooking);
        Yacht yacht = productService.findById(dto.yacht())
                .filter(Yacht.class::isInstance)
                .map(Yacht.class::cast)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Skipper skipper = productService.findById(dto.skipper())
                .filter(Skipper.class::isInstance)
                .map(Skipper.class::cast)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!skipper.getTypes().contains(CrewType.SKIPPER)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The crew member is not a skipper");
        }
        PlaceTree tree = geographyService.tree();
        String marina = GeoRef.of(departureFor(yacht, null, tree)).toString();
        geographyService.requireCoveredPoint(tree, skipper.departureScopes(), marina);

        CreateBookingDto request = CreateBookingDto.builder()
                .from(dto.from())
                .to(dto.to())
                .guests(dto.guests())
                .departure(marina)
                .message(dto.message())
                .build();
        Booking yachtBooking = request(authUser, request.toBuilder().product(dto.yacht()).build(), true);
        Booking skipperBooking = request(authUser, request.toBuilder().product(dto.skipper()).build(), true);
        yachtBooking.setCompanion(skipperBooking);
        skipperBooking.setCompanion(yachtBooking);
        emailAfterCommit(yachtBooking.getUser(), emailFacade::sendBookingRequestUser);
        announceRequest(yachtBooking);
        announceRequest(skipperBooking);
        return new CreatedTripResponse(yachtBooking.getId(), skipperBooking.getId(), skippitSettingsService.settings().getSkipPayment());
    }

    private Booking request(AuthUser authUser, CreateBookingDto dto, boolean alwaysRequireApproval) {
        ProductType type = productService.getType(dto.getProduct());
        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(dto.getFrom(), dto.getTo());
        // the lock comes before the availability check, so a parallel request for this product waits and then sees this booking
        productService.lockForBooking(dto.getProduct());
        if (!productService.isProductAvailable(dto.getProduct(), dates)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (productService.isSelf(dto.getProduct(), authUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        Class<?> validationGroup = switch (type) {
            case SKIPPER -> CreateBookingSkipperValidation.class;
            case YACHT -> CreateBookingYachtValidation.class;
            case CREW -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        };
        if (!validator.validate(dto, validationGroup).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        List<AvailabilityDate> availabilities = genericAvailabilityService.check(dto.getProduct(), dates);
        if (ListUtils.isEmpty(availabilities)) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        SkippitSettings settings = skippitSettingsService.settings();
        User user = userService.findById(authUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Product product = productService.findById(dto.getProduct())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Place departure = departureFor(product, dto.getDeparture(), geographyService.tree());
        LocalDate from = Collections.min(dates);
        Booking booking = Booking.builder()
                .status(Status.ACTIVE)
                .productType(type)
                .bookStatus(BookStatus.APPROVAL_PENDING)
                .paymentStatus(PaymentStatus.PAYMENT_PENDING)
                .user(user)
                .product(product)
                .from(from)
                .to(Collections.max(dates).plusDays(1))
                .guests(dto.getGuests())
                .offer(Offer.forDates(dates, availabilities, settings))
                .isHighSeason(isHighSeason(from, settings))
                .requireApproval(
                    alwaysRequireApproval || availabilityService.findByProductId(dto.getProduct())
                        .map(Availability::getRequireApproval)
                        .orElse(Boolean.TRUE)
                )
                .cancellation(cancellation(from, settings))
                .departure(departure)
                .build();
        if (ProductType.SKIPPER.equals(type)) {
            booking.setConversation(Conversation.create(user, product.getUser()));
        }
        else {
            booking.setMessage(dto.getMessage());
        }
        Booking saved = save(booking);

        if (StringUtils.hasText(dto.getMessage()) && saved.getConversation() != null) {
            messagingFacade.saveMessage(authUser.getId(), saved.getConversation().getId(), dto.getMessage());
        }

        return saved;
    }

    private Place departureFor(Product product, String departure, PlaceTree tree) {
        if (product instanceof Skipper skipper) {
            return geographyService.requireCoveredPoint(tree, skipper.departureScopes(), departure);
        }
        if (!(product instanceof Yacht yacht)) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
        Place point = Optional.ofNullable(yacht.getDeparture())
                .flatMap(marina -> tree.place(marina.getId()))
                .filter(tree::isOpenPoint)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (departure != null && !GeoRef.of(point).equals(GeoRef.parse(departure))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The yacht departs from " + GeoRef.of(point));
        }
        return point;
    }

    private void announceRequest(Booking booking) {
        pushNotifier.bookingChanged(booking, booking.getUser().getId());
        emailHostsAfterCommit(booking, emailFacade::sendBookingRequestBusiness);
    }

    public void confirmInstant(Booking booking) {
        booking.setBookStatus(BookStatus.APPROVED);
        pushNotifier.bookingChanged(booking, null);
        emailAfterCommit(booking.getUser(), recipient -> emailFacade.sendInstantBookingUser(recipient, booking.getFrom(), booking.getTo()));
        emailHostsAfterCommit(booking, recipient -> emailFacade.sendInstantBookingBusiness(recipient, booking.getFrom(), booking.getTo()));
    }

    public BookingResponse approve(AuthUser actor, Long bookingId) {
        Booking booking = findForHostUpdate(actor, bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        changeStatus(booking, BookStatus.APPROVED, this::settleApproval);
        if (!booking.isUndecidedTrip()) {
            emailAfterCommit(booking.getUser(), emailFacade::sendBookingRequestApprove);
            Stream.of(booking, booking.getCompanion()).filter(Objects::nonNull).forEach(side -> {
                pushNotifier.bookingChanged(side, actor.getId());
                confirmYachtIfPaid(side);
            });
        }
        return BookingResponse.from(booking, mediaUrls);
    }

    public void confirmYachtIfPaid(Booking booking) {
        if (!booking.isPaid() || !nausysBookingService.books(booking)) {
            return;
        }
        afterCommit(() -> {
            try {
                newTransaction.executeWithoutResult(status -> confirmYacht(booking.getId()));
            }
            catch (RuntimeException e) {
                logger.error("Could not turn the Nausys option of booking {} into a reservation", booking.getId(), e);
            }
        });
    }

    private void confirmYacht(Long bookingId) {
        repo.findForUpdateById(bookingId)
                .filter(this::isApprovedAndPaid)
                .ifPresent(booking -> nausysBookingService.confirm(bookingId));
    }

    private boolean isApprovedAndPaid(Booking booking) {
        return booking.getBookStatus() == BookStatus.APPROVED && booking.isPaid();
    }

    public void bookAtNausys(Long bookingId) {
        Booking booking = repo.findForUpdateById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!isApprovedAndPaid(booking) || !nausysBookingService.books(booking)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        nausysBookingService.hold(booking);
        nausysBookingService.confirm(bookingId);
    }

    private void settleApproval(Booking booking) {
        Booking companion = booking.getCompanion();
        if (companion == null) {
            holdYachtAndCapturePayment(booking);
            return;
        }
        if (companion.getBookStatus() == BookStatus.APPROVAL_PENDING) {
            nausysBookingService.hold(booking);
            return;
        }
        Booking yacht = booking.getProductType() == ProductType.YACHT ? booking : companion;
        Booking skipper = yacht == booking ? companion : booking;
        if (yacht == booking) {
            holdYachtAndCapturePayment(yacht);
        }
        else {
            // not released when the card fails: this side stays accepted
            nausysBookingService.hold(yacht);
            capturePayment(yacht);
        }
        try {
            capturePayment(skipper);
        }
        catch (ResponseStatusException e) {
            if (!yacht.isPaid()) {
                if (yacht == booking) {
                    releaseYacht(yacht.getId());
                }
                throw e;
            }
            // the yacht is already charged, so the trip stays approved and the customer can pay the skipper again
            voidPayment(skipper);
            skipper.setBraintreeId(null);
        }
    }

    private void holdYachtAndCapturePayment(Booking booking) {
        nausysBookingService.hold(booking);
        try {
            capturePayment(booking);
        }
        catch (ResponseStatusException e) {
            releaseYacht(booking.getId());
            throw e;
        }
    }

    private void releaseYacht(Long bookingId) {
        try {
            nausysBookingService.release(bookingId);
        }
        catch (RuntimeException e) {
            logger.error("Could not release the Nausys option of booking {}", bookingId, e);
        }
    }

    public BookingResponse reject(AuthUser actor, Long bookingId) {
        Booking booking = findForHostUpdate(actor, bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        changeStatus(booking, BookStatus.REJECTED, this::returnWholePayment);
        pushNotifier.bookingChanged(booking, actor.getId());
        emailAfterCommit(booking.getUser(), emailFacade::sendBookingRequestReject);
        return BookingResponse.from(booking, mediaUrls);
    }

    public BookingResponse cancel(AuthUser actor, Long bookingId) {
        Booking booking = findForHostUpdate(actor, bookingId)
                .or(() -> repo.findForUpdateByIdAndUserId(bookingId, actor.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean byCustomer = !actor.isAdmin() && booking.getUser().getId().equals(actor.getId());
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        boolean tooLate = byCustomer ? !booking.isCancelableByCustomer(today) : !actor.isAdmin() && booking.isPaidAndEnded(today);
        if (tooLate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        // the owner hears of an instant booking only once it is paid, so its cancellation before that would confuse them
        boolean ownerKnows = !booking.isUnpaidInstant();
        changeStatus(booking, BookStatus.CANCELED, byCustomer ? paid -> returnPayment(paid, paid.customerRefund(today)) : this::returnWholePayment);
        if (ownerKnows || !byCustomer) {
            pushNotifier.bookingChanged(booking, actor.getId());
        }
        emailAfterCommit(booking.getUser(), emailFacade::sendBookingCanceled);
        if (byCustomer && ownerKnows) {
            emailHostsAfterCommit(booking, recipient -> emailFacade.sendBookingCanceledBusiness(recipient, booking.getFrom(), booking.getTo()));
        }
        return BookingResponse.from(booking, mediaUrls);
    }

    @Transactional(readOnly = true)
    public List<Long> findUnansweredRequestIds(Duration age) {
        return repo.findUnansweredRequestIds(LocalDateTime.now().minus(age));
    }

    public void expireRequest(Long bookingId, Duration age) {
        repo.lockTrip(bookingId);
        Booking booking = repo.findForUpdateById(bookingId)
                .filter(Booking::isUnansweredRequest)
                .orElse(null);
        if (booking == null) {
            return;
        }
        changeStatus(booking, BookStatus.CANCELED, this::voidPayment);
        if (expiredLongAgo(booking, age)) {
            return;
        }
        pushNotifier.bookingChanged(booking, null);
        Consumer<Recipient> sendExpired = recipient -> emailFacade.sendBookingRequestExpired(recipient, booking.getFrom(), booking.getTo());
        emailAfterCommit(booking.getUser(), sendExpired);
        emailHostsAfterCommit(booking, sendExpired);
    }

    @Transactional(readOnly = true)
    public List<Long> findUnpaidInstantIds(Duration age) {
        return repo.findUnpaidInstantIds(LocalDateTime.now().minus(age));
    }

    public Optional<Booking> findUnpaidInstantForUpdate(Long bookingId) {
        return repo.findForUpdateById(bookingId).filter(Booking::isUnpaidInstant);
    }

    public void expireUnpaidInstant(Booking booking, Duration age) {
        changeStatus(booking, BookStatus.CANCELED, this::voidPayment);
        if (expiredLongAgo(booking, age)) {
            return;
        }
        User owner = booking.getProduct().getUser();
        pushNotifier.bookingChanged(booking, owner == null ? null : owner.getId());
        emailAfterCommit(booking.getUser(), recipient -> emailFacade.sendInstantBookingExpired(recipient, booking.getFrom(), booking.getTo()));
    }

    private boolean expiredLongAgo(Booking booking, Duration age) {
        return booking.getInsertedAt().isBefore(LocalDateTime.now().minus(age).minus(MAX_ANNOUNCED_EXPIRY_DELAY));
    }

    @Transactional(readOnly = true)
    public List<Long> findAwaitingRefundIds() {
        return repo.findAwaitingRefundIds();
    }

    public void refund(Long bookingId) {
        Booking booking = repo.findForUpdateById(bookingId)
                .filter(Booking::awaitsRefund)
                .orElse(null);
        if (booking == null || !paymentGateway.refundOnce(booking.getBraintreeId(), booking.getRefundAmount())) {
            return;
        }
        booking.setRefundedAt(LocalDateTime.now());
        emailAfterCommit(booking.getUser(), recipient -> emailFacade.sendBookingRefunded(recipient, booking.getFrom(), booking.getTo(), booking.getRefundAmount()));
    }

    private Optional<Booking> findForHostUpdate(AuthUser actor, Long bookingId) {
        repo.lockTrip(bookingId);
        return actor.isAdmin()
                ? repo.findForUpdateById(bookingId)
                : repo.findForUpdateByIdAndProductUserId(bookingId, actor.getId());
    }

    private void changeStatus(Booking booking, BookStatus status, Consumer<Booking> settlePayment) {
        boolean mustBePaidFirst = booking.isUnpaidInstant() && status != BookStatus.CANCELED;
        if (mustBePaidFirst || !booking.getBookStatus().canChangeTo(status)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        if (status == BookStatus.APPROVED) {
            refuseIfDatesTaken(booking);
        }
        boolean endsTrip = status != BookStatus.APPROVED && booking.isUndecidedTrip();
        settlePayment.accept(booking);
        booking.setBookStatus(status);
        if (status != BookStatus.APPROVED) {
            afterCommit(() -> releaseYacht(booking.getId()));
        }
        if (endsTrip) {
            Booking companion = booking.getCompanion();
            changeStatus(companion, BookStatus.CANCELED, this::voidPayment);
            pushNotifier.bookingChanged(companion, null);
            emailHostsAfterCommit(companion, recipient -> emailFacade.sendBookingCanceledBusiness(recipient, companion.getFrom(), companion.getTo()));
        }
    }

    private void emailHostsAfterCommit(Booking booking, Consumer<Recipient> send) {
        User host = booking.getProduct().getUser();
        List<User> hosts = host != null ? List.of(host) : userService.findAllAdmins();
        hosts.forEach(user -> emailAfterCommit(user, send));
    }

    private void emailAfterCommit(User user, Consumer<Recipient> send) {
        afterCommit(() -> {
            try {
                user.findRecipient().ifPresent(send);
            }
            catch (Exception e) {
                logger.error("Could not send booking email to user {}", user.getId(), e);
            }
        });
    }

    public void refuseIfDatesTaken(Booking booking) {
        // the status is checked here, not in the query: the lock must also wait for an overlapping booking that is being approved or paid right now
        if (repo.findOverlappingForUpdate(booking.getId()).stream().anyMatch(Booking::isApprovedOrPaid)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    private void capturePayment(Booking booking) {
        if (!booking.holdsAuthorizedPayment()) {
            return;
        }
        paymentGateway.chargeHeld(booking.getBraintreeId());
        booking.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
    }

    private void returnWholePayment(Booking booking) {
        returnPayment(booking, booking.getOffer().getTotal());
    }

    private void returnPayment(Booking booking, int refund) {
        if (booking.getPayout() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        if (booking.isPaid()) {
            booking.setRefundAmount(refund);
            return;
        }
        voidPayment(booking);
    }

    private void voidPayment(Booking booking) {
        if (!booking.holdsAuthorizedPayment()) {
            return;
        }
        try {
            paymentGateway.release(booking.getBraintreeId());
        }
        catch (PaymentGatewayException e) {
            // a refused release is not fatal: a hold that cannot be released, such as an expired one, holds no money
            logger.warn("Booking {} closes although its payment {} could not be released", booking.getId(), booking.getBraintreeId());
        }
    }

    private void afterCommit(Runnable action) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                action.run();
            }
        });
    }

    private boolean isHighSeason(LocalDate date, SkippitSettings settings) {
        return (
            date.isEqual(settings.getHighSeasonDateFrom()) ||
            date.isEqual(settings.getHighSeasonDateTo()) ||
            (date.isAfter(settings.getHighSeasonDateFrom()) && date.isBefore(settings.getHighSeasonDateTo()))
        );
    }

    private Cancellation cancellation(LocalDate date, SkippitSettings settings) {
        boolean highSeason = isHighSeason(date, settings);
        return new Cancellation(
            date.minusDays(highSeason ? settings.getHighSeasonFullRefundDays() : settings.getLowSeasonFullRefundDays()),
            date.minusDays(highSeason ? settings.getHighSeasonPartialRefundDays() : settings.getLowSeasonPartialRefundDays()),
            settings.getPartialRefundPercent()
        );
    }
}
