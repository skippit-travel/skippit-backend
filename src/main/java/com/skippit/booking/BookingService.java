package com.skippit.booking;

import com.skippit.availability.Availability;
import com.skippit.availability.AvailabilityService;
import com.skippit.availability.GenericAvailabilityService;
import com.skippit.common.AbstractService;
import com.skippit.common.ActiveTimezones;
import com.skippit.common.DateUtils;
import com.skippit.common.PageFilters;
import com.skippit.common.RepositoryUtils;
import com.skippit.common.Status;
import com.skippit.common.Trip;
import com.skippit.config.SkippitProperties;
import com.skippit.email.EmailFacade;
import com.skippit.email.Recipient;
import com.skippit.location.GeoRef;
import com.skippit.location.GeographyService;
import com.skippit.location.Place;
import com.skippit.location.PlaceResponse;
import com.skippit.location.PlaceTree;
import com.skippit.messaging.Conversation;
import com.skippit.messaging.MessagingFacade;
import com.skippit.payment.PaymentGateway;
import com.skippit.payment.PaymentGatewayException;
import com.skippit.payment.PaymentRequest;
import com.skippit.payment.PaymentState;
import com.skippit.product.ProductService;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.product.ProductType;
import com.skippit.provider.SupplierQuote;
import com.skippit.provider.SupplierState;
import com.skippit.provider.YachtSupply;
import com.skippit.push.PushNotifier;
import com.skippit.security.model.AuthUser;
import com.skippit.settings.SkippitSettings;
import com.skippit.settings.SkippitSettingsService;
import com.skippit.skipper.CrewType;
import com.skippit.skipper.Skipper;
import com.skippit.skipper.SkipperService;
import com.skippit.storage.MediaUrls;
import com.skippit.user.User;
import com.skippit.user.UserService;
import com.skippit.yacht.CharterType;
import com.skippit.yacht.VesselRepository;
import com.skippit.yacht.Yacht;
import com.skippit.yacht.YachtOffers;
import com.skippit.yacht.YachtRepository;
import com.skippit.yacht.YachtService;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

@Service
public class BookingService extends AbstractService<Booking, BookingRepository> {
    // an expiry noticed later than this stays silent: the first run after a deploy or an outage would announce long-dead requests
    private static final Duration MAX_ANNOUNCED_EXPIRY_DELAY = Duration.ofDays(1);
    private static final Duration QUOTE_LIFETIME = Duration.ofMinutes(30);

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
    private final BookingViews bookingViews;
    private final YachtSupply yachtSupply;
    private final YachtOffers yachtOffers;
    private final YachtRepository yachtRepository;
    private final VesselRepository vesselRepository;
    private final QuoteRepository quoteRepository;
    private final SkipperService skipperService;
    private final ApplicationEventPublisher events;
    private final Duration paymentWindow;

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
            BookingViews bookingViews,
            YachtSupply yachtSupply,
            YachtOffers yachtOffers,
            YachtRepository yachtRepository,
            VesselRepository vesselRepository,
            QuoteRepository quoteRepository,
            SkipperService skipperService,
            ApplicationEventPublisher events,
            SkippitProperties skippitProperties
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
        this.bookingViews = bookingViews;
        this.yachtSupply = yachtSupply;
        this.yachtOffers = yachtOffers;
        this.yachtRepository = yachtRepository;
        this.vesselRepository = vesselRepository;
        this.quoteRepository = quoteRepository;
        this.skipperService = skipperService;
        this.events = events;
        this.paymentWindow = skippitProperties.getBooking().getRequestExpiry().getAge();
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> findForUser(Long userId, Pageable pageable, Locale locale) {
        return bookingViews.summaries(repo.findAllByUserId(userId, pageable), userId, locale);
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> findForUser(Long userId, PageFilters pageFilters, String quickFilter, String @Nullable [] sort, Locale locale) {
        LocalDate now = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        Specification<Booking> specs = BookingsSpecs.forHost(userId);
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
        return bookingViews.summaries(repo.findAll(specs, pageable), userId, locale);
    }

    @Transactional(readOnly = true)
    public List<AdminBookingResponse> findAllForAdmin() {
        List<Booking> bookings = repo.findAll();
        Map<Long, SupplierState> states = yachtSupply.states(bookings);
        Set<Long> withSupplierWork = Set.copyOf(findOpenSupplierWork());
        return bookings.stream()
                .map(booking -> AdminBookingResponse.from(booking, yachtSupply.books(booking),
                        yachtSupply.books(booking) && withSupplierWork.contains(booking.getId()), states.get(booking.getId())))
                .toList();
    }

    public Optional<Booking> findLockedForCustomer(Long id, Long userId) {
        return repo.lockTripWithoutWaiting(id, userId).stream().filter(booking -> booking.getId().equals(id)).findFirst();
    }

    public Optional<Booking> findByIdAndHost(Long orderId, Long hostId) {
        return repo.findByIdAndHostId(orderId, hostId);
    }

    @Transactional(readOnly = true)
    public Optional<BookingDetailsResponse> findDetailsByIdAndHost(Long id, Long hostId, Locale locale) {
        return repo.findByIdAndHostId(id, hostId)
                .map(booking -> bookingViews.details(booking, hostId, locale));
    }

    @Transactional(readOnly = true)
    public Optional<BookingDetailsResponse> findDetailsForUser(Long id, Long userId, Locale locale) {
        return repo.findOneByIdAndUserId(id, userId)
                .map(booking -> bookingViews.details(booking, userId, locale));
    }

    public Offer createOffer(Long productId, LocalDate from, LocalDate to) {
        Trip trip = upcomingTrip(from, to);
        if (!productService.isPricedFor(productId, trip)) return null;
        return Offer.forDates(trip.days(), genericAvailabilityService.pricedDates(productId, trip), skippitSettingsService.settings());
    }

    public BookingOverviewResponse overview(AuthUser user, Long productId, LocalDate from, LocalDate to, Integer guests, String departure, Long skipperId,
                                            Locale locale) {
        if (productService.getType(productId) == ProductType.YACHT) {
            return yachtOverview(user, productId, from, to, guests, departure, skipperId, locale);
        }
        if (skipperId != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only a yacht trip takes a skipper");
        }
        Trip trip = upcomingTrip(from, to);
        if (!(productService.findAvailable(productId, trip).orElse(null) instanceof Skipper skipper)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "trip.unavailable");
        }

        SkippitSettings settings = skippitSettingsService.settings();
        PlaceTree tree = geographyService.tree();
        PlaceResponse location = departure == null
                ? null
                : tree.response(geographyService.requireCoveredPoint(tree, skipper.departureScopes(), departure), locale);

        return new BookingOverviewResponse(
                ProductTeaserResponse.from(skipper, mediaUrls),
                OfferResponse.from(Offer.forDates(trip.days(), genericAvailabilityService.pricedDates(productId, trip), settings)),
                CancellationResponse.from(cancellation(trip.from(), settings)),
                new OverviewParams(trip.from(), trip.checkout(), guests, location),
                isHighSeason(trip.from(), settings),
                skipper.getAvailability().getRequireApproval(),
                null,
                null
        );
    }

    private BookingOverviewResponse yachtOverview(AuthUser user, Long productId, LocalDate from, LocalDate to, Integer guests, String departure, Long skipperId,
                                                  Locale locale) {
        YachtService.requireGuests(guests);
        if (skipperId != null && guests == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A trip with a skipper needs the guests");
        }
        Trip trip = upcomingTrip(from, to);
        PlaceTree tree = geographyService.tree();
        boolean live = guests != null && yachtRepository.findById(productId).map(Yacht::getBookingConnection).map(yachtSupply::books).orElse(false);
        YachtOffers.YachtOffer found = chosenOffer(productId, departure, trip, guests, live);
        Place point = found.schedule().getDeparture();
        SkippitSettings settings = skippitSettingsService.settings();
        Skipper skipper = skipperId == null ? null : tripSkipper(user, found.yacht(), skipperId, point, trip);
        Quote quote = guests == null ? null : quoteRepository.save(quote(found, guests, settings, LocalDateTime.now(), skipper));
        return new BookingOverviewResponse(
                ProductTeaserResponse.from(found.yacht(), mediaUrls),
                OfferResponse.from(quote != null ? quote.getOffer() : found.offer()),
                CancellationResponse.from(cancellation(trip.from(), settings)),
                new OverviewParams(trip.from(), trip.checkout(), guests, tree.response(point.getId(), locale)),
                isHighSeason(trip.from(), settings),
                found.yacht().getAvailability().getRequireApproval() || yachtSupply.books(found.yacht().getBookingConnection()),
                QuoteResponse.from(quote),
                quote == null ? null : OfferResponse.from(quote.getSkipperOffer())
        );
    }

    private Skipper tripSkipper(AuthUser user, Yacht yacht, Long skipperId, Place point, Trip trip) {
        if (yacht.getCharterType() == CharterType.SKIPPERED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The yacht comes with its own skipper");
        }
        if (!skipperService.isEligibleForYachtTrip(user, skipperId, point, trip)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "trip.unavailable");
        }
        return productService.findById(skipperId).filter(Skipper.class::isInstance).map(Skipper.class::cast)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "trip.unavailable"));
    }

    private Offer skipperOffer(Long skipperId, Trip trip, SkippitSettings settings) {
        return Offer.forDates(trip.days(), genericAvailabilityService.pricedDates(skipperId, trip), settings);
    }

    private static Trip upcomingTrip(LocalDate from, LocalDate to) {
        Trip trip = Trip.of(from, to).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose both dates, the return on or after the arrival"));
        if (trip.startsBefore(DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS))) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "trip.unavailable");
        }
        return trip;
    }

    private Quote quote(YachtOffers.YachtOffer found, Integer guests, SkippitSettings settings, LocalDateTime now, Skipper skipper) {
        Yacht yacht = found.yacht();
        LocalDate from = found.trip().from();
        Optional<SupplierQuote> live = yachtSupply.quote(yacht, found.schedule(), from, found.trip().checkout(), guests);
        return Quote.builder()
                .id(UUID.randomUUID())
                .insertedAt(now)
                .expiresAt(now.plus(QUOTE_LIFETIME))
                .product(yacht)
                .from(from)
                .to(found.trip().checkout())
                .guests(guests)
                .departure(found.schedule().getDeparture())
                .returnPoint(found.schedule().getReturnPoint())
                .bookingConnection(yacht.getBookingConnection())
                .bookingSourceVersion(yacht.getBookingSourceVersion())
                .termsVersion(yacht.getTermsVersion())
                .offer(live.map(supplied -> Offer.of(supplied.amount(), settings)).orElse(found.offer()))
                .skipper(skipper)
                .skipperOffer(skipper == null ? null : skipperOffer(skipper.getId(), found.trip(), settings))
                .currency(Quote.CURRENCY)
                .highSeason(isHighSeason(from, settings))
                .cancellation(cancellation(from, settings))
                .base(found.schedule().getBase())
                .checkInTime(found.schedule().getCheckInTime())
                .checkOutTime(found.schedule().getCheckOutTime())
                .live(live.isPresent())
                .breakdown(live.map(SupplierQuote::breakdown).orElse(null))
                .supplierTerms(live.map(SupplierQuote::privateTerms).orElse(null))
                .build();
    }

    public CreatedBookingResponse create(AuthUser authUser, CreateBookingDto dto) {
        Booking booking = request(authUser, dto, false, freshQuote(dto));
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
                booking.getRequireApproval()
        );
    }

    public CreatedTripResponse createTrip(AuthUser authUser, CreateTripDto dto) {
        Quote fresh = freshQuote(CreateBookingDto.builder()
                .product(dto.yacht())
                .from(dto.from())
                .to(dto.to())
                .guests(dto.guests())
                .departure(dto.departure())
                .quote(dto.quote())
                .build());
        // the boat first, then the products in id order, as every request does, so two requests cannot wait for each other
        lockVesselOf(dto.yacht());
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
        if (yacht.getCharterType() == CharterType.SKIPPERED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The yacht comes with its own skipper");
        }
        PlaceTree tree = geographyService.tree();
        Place marina = geographyService.requireCoveredPoint(tree, skipper.departureScopes(), GeoRef.of(fresh.getDeparture()).toString());
        Trip trip = upcomingTrip(dto.from(), dto.to());
        if (!productService.isProductAvailable(skipper.getId(), trip)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "trip.unavailable");
        }
        fresh.setSkipper(skipper);
        fresh.setSkipperOffer(skipperOffer(skipper.getId(), trip, skippitSettingsService.settings()));

        CreateBookingDto request = CreateBookingDto.builder()
                .from(dto.from())
                .to(dto.to())
                .guests(dto.guests())
                .departure(GeoRef.of(marina).toString())
                .message(dto.message())
                .build();
        Booking yachtBooking = request(authUser, request.toBuilder().product(dto.yacht()).quote(dto.quote()).build(), true, fresh);
        Booking skipperBooking = request(authUser, request.toBuilder().product(dto.skipper()).build(), true, null);
        yachtBooking.setCompanion(skipperBooking);
        skipperBooking.setCompanion(yachtBooking);
        emailAfterCommit(yachtBooking.getUser(), emailFacade::sendBookingRequestUser);
        announceRequest(yachtBooking);
        announceRequest(skipperBooking);
        return new CreatedTripResponse(yachtBooking.getId(), skipperBooking.getId(), skippitSettingsService.settings().getSkipPayment());
    }

    private Quote freshQuote(CreateBookingDto dto) {
        if (dto.getProduct() == null || productService.getType(dto.getProduct()) != ProductType.YACHT) {
            return null;
        }
        if (!validator.validate(dto, CreateBookingYachtValidation.class).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Quote accepted = acceptedQuote(dto);
        if (dto.getDeparture() == null) {
            PlaceTree tree = geographyService.tree();
            Place quoted = tree.place(accepted.getDeparture().getId()).filter(tree::isOpenPoint)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "trip.unavailable"));
            dto.setDeparture(GeoRef.of(quoted).toString());
        }
        boolean live = yachtRepository.findById(dto.getProduct()).map(Yacht::getBookingConnection).map(yachtSupply::books).orElse(false);
        YachtOffers.YachtOffer found = chosenOffer(dto.getProduct(), dto.getDeparture(), upcomingTrip(dto.getFrom(), dto.getTo()), dto.getGuests(), live);
        return quote(found, dto.getGuests(), skippitSettingsService.settings(), LocalDateTime.now(), null);
    }

    private Quote acceptedQuote(CreateBookingDto dto) {
        return quoteRepository.findById(dto.getQuote())
                .filter(found -> found.getProduct().getId().equals(dto.getProduct()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "quote.unknown"));
    }

    private YachtOffers.YachtOffer chosenOffer(Long yachtId, String departure, Trip trip, Integer guests, boolean live) {
        PlaceTree tree = geographyService.tree();
        List<Long> points = departure == null
                ? YachtOffers.openPoints(tree)
                : List.of(geographyService.requireOpenPoint(tree, departure).getId());
        return yachtOffers.matches(yachtId, points, trip, guests, live).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "trip.unavailable"));
    }

    private Booking request(AuthUser authUser, CreateBookingDto dto, boolean alwaysRequireApproval, Quote fresh) {
        ProductType type = productService.getType(dto.getProduct());
        if (type == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Class<?> validationGroup = switch (type) {
            case SKIPPER -> CreateBookingSkipperValidation.class;
            case YACHT -> CreateBookingYachtValidation.class;
            case CREW -> throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        };
        if (!validator.validate(dto, validationGroup).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Booking booking = type == ProductType.YACHT ? yachtTerms(dto, fresh) : skipperTerms(dto);
        if (productService.isSelf(dto.getProduct(), authUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        User user = userService.findById(authUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        booking.setStatus(Status.ACTIVE);
        booking.setProductType(type);
        booking.setBookStatus(BookStatus.APPROVAL_PENDING);
        booking.setPaymentStatus(PaymentStatus.PAYMENT_PENDING);
        booking.setUser(user);
        booking.setRequireApproval(alwaysRequireApproval || yachtSupply.books(booking) || availabilityService.findByProductId(dto.getProduct())
                .map(Availability::getRequireApproval)
                .orElse(Boolean.TRUE));
        booking.setHost(booking.getProduct().getUser());
        if (booking.getHost() != null) {
            booking.setConversation(Conversation.create(user, booking.getHost()));
        }
        if (ProductType.YACHT.equals(type)) {
            booking.setMessage(dto.getMessage());
        }
        Booking saved = saveCommitment(booking);

        if (StringUtils.hasText(dto.getMessage()) && saved.getConversation() != null) {
            messagingFacade.saveMessage(authUser.getId(), saved.getConversation().getId(), dto.getMessage());
        }

        return saved;
    }

    private Booking skipperTerms(CreateBookingDto dto) {
        Trip trip = upcomingTrip(dto.getFrom(), dto.getTo());
        // the lock comes before the availability check, so a parallel request for this product waits and then sees this booking
        productService.lockForBooking(dto.getProduct());
        if (!productService.isProductAvailable(dto.getProduct(), trip)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "trip.unavailable");
        }
        Skipper skipper = productService.findById(dto.getProduct())
                .filter(Skipper.class::isInstance)
                .map(Skipper.class::cast)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        SkippitSettings settings = skippitSettingsService.settings();
        return Booking.builder()
                .product(skipper)
                .from(trip.from())
                .to(trip.checkout())
                .guests(dto.getGuests())
                .offer(skipperOffer(dto.getProduct(), trip, settings))
                .isHighSeason(isHighSeason(trip.from(), settings))
                .cancellation(cancellation(trip.from(), settings))
                .departure(geographyService.requireCoveredPoint(geographyService.tree(), skipper.departureScopes(), dto.getDeparture()))
                .build();
    }

    private Booking yachtTerms(CreateBookingDto dto, Quote fresh) {
        lockVesselOf(dto.getProduct());
        productService.lockForBooking(dto.getProduct());
        Quote quote = acceptedQuote(dto);
        LocalDateTime now = LocalDateTime.now();
        if (quote.isExpired(now)) {
            throw new QuoteConflictException("quote.expired");
        }
        YachtOffers.YachtOffer found = chosenOffer(dto.getProduct(), dto.getDeparture(), upcomingTrip(dto.getFrom(), dto.getTo()), dto.getGuests(), fresh != null && fresh.isLive());
        Quote current = Objects.requireNonNull(fresh);
        if (!quote.isFor(dto.getProduct(), current.getFrom(), current.getTo(), dto.getGuests()) || !quote.sameTerms(current)) {
            throw new QuoteConflictException("quote.changed");
        }
        return Booking.builder()
                .product(found.yacht())
                .vessel(found.yacht().getVessel())
                .quote(quote)
                .from(current.getFrom())
                .to(current.getTo())
                .guests(current.getGuests())
                .offer(current.getOffer())
                .currency(current.getCurrency())
                .isHighSeason(current.getHighSeason())
                .cancellation(current.getCancellation())
                .departure(current.getDeparture())
                .returnPoint(current.getReturnPoint())
                .bookingConnection(current.getBookingConnection())
                .base(quote.getBase())
                .checkInTime(quote.getCheckInTime())
                .checkOutTime(quote.getCheckOutTime())
                .breakdown(quote.getBreakdown())
                .build();
    }

    private void lockVesselOf(Long yachtId) {
        Long vesselId = yachtRepository.findVesselId(yachtId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        vesselRepository.lockById(vesselId);
    }

    private Booking saveCommitment(Booking booking) {
        try {
            return repo.saveAndFlush(booking);
        }
        catch (DataIntegrityViolationException e) {
            String cause = String.valueOf(e.getMostSpecificCause().getMessage());
            if (!cause.contains("no_overlap")) throw e;
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The dates were just taken");
        }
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

    public BookingResponse approve(AuthUser actor, Long bookingId, Locale locale) {
        Booking booking = findForHostUpdate(actor, bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        requireHostDecision(booking);
        changeStatus(booking, BookStatus.APPROVED, unsettled -> {});
        settleApproval(booking);
        if (!booking.isUndecidedTrip()) {
            List<Booking> approved = sidesOf(booking).filter(side -> side.getPaymentDueAt() == null).toList();
            approved.forEach(side -> pushNotifier.bookingChanged(side, actor.getId()));
            if (!approved.isEmpty()) {
                emailAfterCommit(booking.getUser(), emailFacade::sendBookingRequestApprove);
            }
        }
        return bookingViews.summary(booking, actor.getId(), locale);
    }

    public void requestSupplierWork(Booking booking) {
        if (booking.getSupplierStatus() != null) {
            events.publishEvent(new SupplierWorkRequested(booking.getId()));
        }
    }

    private void settleApproval(Booking booking) {
        Booking companion = booking.getCompanion();
        Booking yacht = booking.getProductType() == ProductType.YACHT ? booking : companion;
        if (yacht != null && yachtSupply.books(yacht)) {
            boolean yachtAccepted = yacht == booking || yacht.getBookStatus() == BookStatus.APPROVED;
            if (yachtAccepted && yacht.getSupplierStatus() == null) {
                yacht.setSupplierStatus(SupplierProgress.HOLDING);
            }
            if (companion != null && companion.getBookStatus() == BookStatus.APPROVED) {
                requestMissingPayment(yacht);
            }
            requestSupplierWork(yacht);
            return;
        }
        if (companion == null) {
            collectPayment(booking);
            return;
        }
        if (companion.getBookStatus() == BookStatus.APPROVAL_PENDING) {
            return;
        }
        Booking skipper = yacht == booking ? companion : booking;
        collectPayment(yacht);
        if (yacht.isPaid() && !skipper.isPaid()) {
            collectPayment(skipper);
        }
    }

    private void collectPayment(Booking booking) {
        if (!booking.holdsAuthorizedPayment()) {
            requestMissingPayment(booking);
            return;
        }
        PaymentState payment = paymentGateway.chargeHeld(booking.getBraintreeId());
        if (payment == PaymentState.AUTHORIZED) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not charge the payment, try again");
        }
        if (payment.isCharged()) {
            confirmPayment(booking);
            return;
        }
        requestPayment(booking);
    }

    private void requestMissingPayment(Booking booking) {
        if (booking.getCompanion() != null && booking.isPayable() && !isPaymentSkipped()) {
            requestPayment(booking);
        }
    }

    public void requestPayment(Booking booking) {
        List<Booking> unpaid = sidesOf(booking).filter(side -> !side.isPaid() && side.getBookStatus().canChangeTo(BookStatus.CANCELED)).toList();
        LocalDateTime dueAt = Stream.concat(Stream.of(LocalDateTime.now().plus(paymentWindow)), unpaid.stream().map(Booking::getSupplierDeadline))
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .orElseThrow();
        (booking.sharesPayment() ? List.of(booking) : unpaid).forEach(this::voidPayment);
        for (Booking side : unpaid) {
            if (side.getBraintreeId() != null) {
                side.setFailedBraintreeId(side.getBraintreeId());
            }
            side.setBraintreeId(null);
            side.setPaymentHeldAt(null);
            side.setPaymentDueAt(dueAt);
            pushNotifier.bookingChanged(side, null);
            emailHostsAfterCommit(side, recipient -> emailFacade.sendBookingPaymentDueBusiness(recipient, side.getFrom(), side.getTo(), dueAt));
        }
        emailAfterCommit(booking.getUser(), recipient -> emailFacade.sendBookingPaymentDue(recipient, booking.getId(), booking.getFrom(), booking.getTo(), dueAt));
    }

    public void confirmPayment(Booking booking) {
        List<Booking> sides = booking.paymentSides();
        List<Booking> awaited = sides.stream().filter(side -> side.getPaymentDueAt() != null).toList();
        sides.forEach(side -> side.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED));
        for (Booking side : awaited) {
            side.setPaymentDueAt(null);
            pushNotifier.bookingChanged(side, null);
            emailHostsAfterCommit(side, recipient -> emailFacade.sendBookingPaidBusiness(recipient, side.getFrom(), side.getTo()));
        }
        if (!awaited.isEmpty()) {
            emailAfterCommit(booking.getUser(), emailFacade::sendBookingRequestApprove);
        }
    }

    private static Stream<Booking> sidesOf(Booking booking) {
        return Stream.of(booking, booking.getCompanion()).filter(Objects::nonNull);
    }

    private boolean isPaymentSkipped() {
        return Boolean.TRUE.equals(skippitSettingsService.settings().getSkipPayment());
    }

    public void closeForSupplier(Booking booking, String reason) {
        booking.setSupplierStatus(SupplierProgress.FAILED);
        booking.setSupplierTask(reason);
        if (booking.getBookStatus().canChangeTo(BookStatus.CANCELED)) {
            changeStatus(booking, BookStatus.CANCELED, this::returnWholePayment);
            pushNotifier.bookingChanged(booking, null);
            emailAfterCommit(booking.getUser(), emailFacade::sendBookingCanceled);
        }
        Booking companion = booking.getCompanion();
        if (companion != null && companion.getBookStatus().canChangeTo(BookStatus.CANCELED)) {
            changeStatus(companion, BookStatus.CANCELED, this::returnWholePayment);
            pushNotifier.bookingChanged(companion, null);
            emailHostsAfterCommit(companion, recipient -> emailFacade.sendBookingCanceledBusiness(recipient, companion.getFrom(), companion.getTo()));
        }
    }

    public AdminBookingResponse acknowledgeSupplierCancellation(AuthUser actor, Long bookingId) {
        Booking booking = repo.findForUpdateById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!booking.awaitsCancellationAcknowledgement()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The supplier has no cancellation to acknowledge");
        }
        booking.setSupplierCancellationAcknowledgedBy(userService.findById(actor.getId()).orElse(null));
        booking.setSupplierCancellationAcknowledgedAt(LocalDateTime.now());
        booking.setSupplierTask("The operator's cancellation is acknowledged; waiting until the supplier shows the reservation released");
        requestSupplierWork(booking);
        return adminResponse(booking);
    }

    public void requireSupplierCheck(Long bookingId) {
        Booking booking = repo.findForUpdateById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!hasSupplierWork(booking)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The booking has no supplier work to check");
        }
    }

    @Transactional(readOnly = true)
    public AdminBookingResponse findForAdmin(Long bookingId) {
        return repo.findById(bookingId).map(this::adminResponse).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private AdminBookingResponse adminResponse(Booking booking) {
        return AdminBookingResponse.from(booking, yachtSupply.books(booking), hasSupplierWork(booking), yachtSupply.states(List.of(booking)).get(booking.getId()));
    }

    private boolean hasSupplierWork(Booking booking) {
        return yachtSupply.books(booking) && repo.findIdsWithSupplierWork(SupplierProgress.OPEN).contains(booking.getId());
    }

    @Transactional(readOnly = true)
    public List<Long> findOpenSupplierWork() {
        return repo.findIdsWithSupplierWork(SupplierProgress.OPEN);
    }

    public void refundLateCapture(Booking booking) {
        for (Booking side : booking.paymentSides()) {
            side.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
            returnWholePayment(side);
        }
    }

    private void markSupplierRelease(Booking booking) {
        SupplierProgress progress = booking.getSupplierStatus();
        if (progress == null || progress == SupplierProgress.FAILED || progress == SupplierProgress.RELEASED) return;
        if (progress == SupplierProgress.HOLDING) {
            booking.setSupplierStatus(SupplierProgress.RELEASED);
            booking.setSupplierTask(null);
            return;
        }
        booking.setSupplierStatus(progress == SupplierProgress.CONFIRMED ? SupplierProgress.CANCELLATION_REQUESTED : SupplierProgress.RELEASING);
        requestSupplierWork(booking);
    }

    public BookingResponse reject(AuthUser actor, Long bookingId, Locale locale) {
        Booking booking = findForHostUpdate(actor, bookingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        requireHostDecision(booking);
        changeStatus(booking, BookStatus.REJECTED, this::returnWholePayment);
        pushNotifier.bookingChanged(booking, actor.getId());
        emailAfterCommit(booking.getUser(), emailFacade::sendBookingRequestReject);
        return bookingViews.summary(booking, actor.getId(), locale);
    }

    public BookingResponse cancel(AuthUser actor, Long bookingId, Locale locale) {
        Booking booking = findForHostUpdate(actor, bookingId)
                .or(() -> repo.findForUpdateByIdAndUserId(bookingId, actor.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        boolean byCustomer = !actor.isAdmin() && booking.getUser().getId().equals(actor.getId());
        LocalDate today = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        boolean tooLate = byCustomer ? !booking.isCancelableByCustomer(today) : !actor.isAdmin() && !booking.isCancelableByHost(today);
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
        return bookingViews.summary(booking, actor.getId(), locale);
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
        changeStatus(booking, BookStatus.CANCELED, this::returnWholePayment);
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
        User host = booking.getHost();
        pushNotifier.bookingChanged(booking, host == null ? null : host.getId());
        emailAfterCommit(booking.getUser(), recipient -> emailFacade.sendInstantBookingExpired(recipient, booking.getFrom(), booking.getTo()));
    }

    @Transactional(readOnly = true)
    public List<Long> findOverduePaymentIds() {
        return repo.findOverduePaymentIds(LocalDateTime.now());
    }

    public Optional<Booking> findOverduePaymentForUpdate(Long bookingId) {
        repo.lockTrip(bookingId);
        return repo.findForUpdateById(bookingId).filter(booking -> booking.isPaymentOverdue(LocalDateTime.now()));
    }

    public void expirePayment(Booking booking) {
        changeStatus(booking, BookStatus.CANCELED, this::voidPayment);
        pushNotifier.bookingChanged(booking, null);
        emailAfterCommit(booking.getUser(), emailFacade::sendBookingCanceled);
        emailHostsAfterCommit(booking, recipient -> emailFacade.sendBookingCanceledBusiness(recipient, booking.getFrom(), booking.getTo()));
    }

    private boolean expiredLongAgo(Booking booking, Duration age) {
        return booking.getInsertedAt().isBefore(LocalDateTime.now().minus(age).minus(MAX_ANNOUNCED_EXPIRY_DELAY));
    }

    @Transactional(readOnly = true)
    public List<Long> findAwaitingRefundIds() {
        return repo.findAwaitingRefundIds();
    }

    public void refund(Long bookingId) {
        repo.lockTrip(bookingId);
        Booking booking = repo.findForUpdateById(bookingId)
                .filter(Booking::awaitsRefund)
                .orElse(null);
        if (booking == null) {
            return;
        }
        if (paymentGateway.wasRefused(booking.getBraintreeId())) {
            failPayment(repo.lockByPayment(booking.getBraintreeId()));
            return;
        }
        if (!paymentGateway.refundOnce(booking.getBraintreeId(), totalRefund(booking.paymentSides()))) {
            return;
        }
        List<Booking> refunded = booking.paymentSides().stream().filter(Booking::awaitsRefund).toList();
        refunded.forEach(side -> side.setRefundedAt(LocalDateTime.now()));
        int amount = totalRefund(refunded);
        emailAfterCommit(booking.getUser(), recipient -> emailFacade.sendBookingRefunded(recipient, booking.getFrom(), booking.getTo(), amount));
    }

    private static int totalRefund(List<Booking> bookings) {
        return bookings.stream().map(Booking::getRefundAmount).filter(Objects::nonNull).mapToInt(Integer::intValue).sum();
    }

    @Transactional(readOnly = true)
    public List<String> findUnsettledPaymentIds() {
        return repo.findUnsettledPaymentIds();
    }

    public void checkSettlement(String paymentId) {
        List<Booking> bookings = repo.lockByPayment(paymentId).stream().filter(Booking::awaitsSettlement).toList();
        if (bookings.isEmpty()) {
            return;
        }
        PaymentState state = paymentGateway.state(paymentId);
        if (state == PaymentState.SETTLED) {
            LocalDateTime now = LocalDateTime.now();
            bookings.forEach(booking -> booking.setPaymentSettledAt(now));
        }
        if (state == PaymentState.UNPAID) {
            failPayment(bookings);
        }
    }

    private void failPayment(List<Booking> bookings) {
        bookings.forEach(booking -> {
            booking.setPaymentStatus(PaymentStatus.PAYMENT_FAILED);
            booking.setRefundAmount(null);
        });
        List<Long> ids = bookings.stream().map(Booking::getId).toList();
        Booking first = bookings.getFirst();
        userService.findAllAdmins().forEach(admin -> emailAfterCommit(admin,
                recipient -> emailFacade.sendBookingPaymentFailed(recipient, ids, first.getFrom(), first.getTo())));
    }

    private static void requireHostDecision(Booking booking) {
        if (!booking.awaitsHostDecision()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    private Optional<Booking> findForHostUpdate(AuthUser actor, Long bookingId) {
        repo.lockTrip(bookingId);
        return actor.isAdmin()
                ? repo.findForUpdateById(bookingId)
                : repo.findForUpdateByIdAndHostId(bookingId, actor.getId());
    }

    private void changeStatus(Booking booking, BookStatus status, Consumer<Booking> settlePayment) {
        boolean mustBePaidFirst = booking.isUnpaidInstant() && status != BookStatus.CANCELED;
        if (mustBePaidFirst || !booking.getBookStatus().canChangeTo(status)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        if (status == BookStatus.APPROVED) {
            refuseIfDatesTaken(booking);
        }
        boolean endsTrip = status != BookStatus.APPROVED && booking.endsWithCompanion();
        settlePayment.accept(booking);
        booking.setBookStatus(status);
        if (status != BookStatus.APPROVED) {
            markSupplierRelease(booking);
        }
        if (endsTrip) {
            Booking companion = booking.getCompanion();
            changeStatus(companion, BookStatus.CANCELED, booking.sharesPayment() ? alreadyReturned -> {} : this::returnWholePayment);
            pushNotifier.bookingChanged(companion, null);
            emailHostsAfterCommit(companion, recipient -> emailFacade.sendBookingCanceledBusiness(recipient, companion.getFrom(), companion.getTo()));
        }
    }

    private void emailHostsAfterCommit(Booking booking, Consumer<Recipient> send) {
        User host = booking.getHost();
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
        if (booking.isPayable() && !isPaymentSkipped()) {
            returnLostPayment(booking);
            return;
        }
        voidPayment(booking);
    }

    private void returnLostPayment(Booking booking) {
        List<Booking> sides = booking.paymentSides();
        paymentGateway.findEarlier(PaymentRequest.of(sides, null)).ifPresent(payment -> {
            sides.forEach(side -> side.setBraintreeId(payment.id()));
            if (payment.charged()) {
                refundLateCapture(booking);
            }
            else {
                voidPayment(booking);
            }
        });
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
