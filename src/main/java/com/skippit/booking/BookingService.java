package com.skippit.booking;

import com.braintreegateway.BraintreeGateway;
import com.braintreegateway.Result;
import com.braintreegateway.Transaction;
import com.braintreegateway.exceptions.BraintreeException;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;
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
import com.skippit.location.LocationResponse;
import com.skippit.location.LocationService;
import com.skippit.location.TransformLocation;
import com.skippit.messaging.Conversation;
import com.skippit.messaging.MessagingFacade;
import com.skippit.product.Product;
import com.skippit.product.ProductService;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.product.ProductType;
import com.skippit.push.PushNotifier;
import com.skippit.security.model.AuthUser;
import com.skippit.settings.SkippitSettings;
import com.skippit.settings.SkippitSettingsService;
import com.skippit.storage.MediaUrls;
import com.skippit.user.User;
import com.skippit.user.UserService;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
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

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
public class BookingService extends AbstractService<Booking, BookingRepository> {
    private final Logger logger = LoggerFactory.getLogger(BookingService.class);

    private final Validator validator;
    private final BraintreeGateway braintreeGateway;
    private final MediaUrls mediaUrls;
    private final EmailFacade emailFacade;
    private final ProductService productService;
    private final MessagingFacade messagingFacade;
    private final LocationService locationService;
    private final AvailabilityService availabilityService;
    private final SkippitSettingsService skippitSettingsService;
    private final GenericAvailabilityService genericAvailabilityService;
    private final PushNotifier pushNotifier;
    private final UserService userService;

    public BookingService(
            BookingRepository repo,
            Validator validator,
            @Lazy BraintreeGateway braintreeGateway,
            MediaUrls mediaUrls,
            EmailFacade emailFacade,
            ProductService productService,
            MessagingFacade messagingFacade,
            LocationService locationService,
            AvailabilityService availabilityService,
            SkippitSettingsService skippitSettingsService,
            GenericAvailabilityService genericAvailabilityService,
            PushNotifier pushNotifier,
            UserService userService
    ) {
        super(repo);
        this.validator = validator;
        this.braintreeGateway = braintreeGateway;
        this.mediaUrls = mediaUrls;
        this.emailFacade = emailFacade;
        this.productService = productService;
        this.messagingFacade = messagingFacade;
        this.locationService = locationService;
        this.availabilityService = availabilityService;
        this.skippitSettingsService = skippitSettingsService;
        this.genericAvailabilityService = genericAvailabilityService;
        this.pushNotifier = pushNotifier;
        this.userService = userService;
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
        return repo.findAll()
                .stream()
                .map(AdminBookingResponse::from)
                .toList();
    }

    public Optional<Booking> findLockedForCustomer(Long id, Long userId) {
        return repo.findLockedByIdAndUserId(id, userId);
    }

    public Optional<Booking> findByIdAndProductUser(Long orderId, Long productUserId) {
        return repo.findByIdAndProductUserId(orderId, productUserId);
    }

    @Transactional(readOnly = true)
    public Optional<BookingDetailsResponse> findDetailsByIdAndProductUser(Long id, Long productUserId) {
        return repo.findByIdAndProductUserId(id, productUserId)
                .map(booking -> BookingDetailsResponse.from(booking, mediaUrls));
    }

    @Transactional(readOnly = true)
    public Optional<BookingDetailsResponse> findDetailsForUser(Long id, Long userId) {
        return repo.findOneByIdAndUserId(id, userId)
                .map(booking -> BookingDetailsResponse.from(booking, mediaUrls));
    }

    public Offer createOffer(Long productId, List<LocalDate> dates) {
        return Offer.forDates(dates, genericAvailabilityService.check(productId, dates), skippitSettingsService.settings());
    }

    public ObjectNode overview(Long productId, LocalDate from, LocalDate to, Integer guests, String departure, Locale locale) {
        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(from, to);
        Product product = productService.getAvailableProductForDates(productId, dates);
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        SkippitSettings settings = skippitSettingsService.settings();
        var productDto = ProductTeaserResponse.from(product, mediaUrls);
        var offer = createOffer(productId, dates);
        var cancellation = cancellation(from, settings);
        LocationResponse location = null;
        if (departure != null) {
            location = locationService.findLocationByCode(departure)
                    .map(loc -> LocationResponse.from(loc, locale))
                    .orElse(null);
        }

        return JsonNodeFactory.instance.objectNode()
                .putPOJO("product", productDto)
                .putPOJO("offer", OfferResponse.from(offer))
                .putPOJO("cancellation", CancellationResponse.from(cancellation))
                .putPOJO("requestParams", new OverviewParams(from, Collections.max(dates).plusDays(1), guests, location))
                .put("isHighSeason", isHighSeason(from, settings))
                .put("requireApproval", product.getAvailability().getRequireApproval());
    }

    public ObjectNode create(AuthUser authUser, CreateBookingDto dto) {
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
                    availabilityService.findByProductId(dto.getProduct())
                        .map(Availability::getRequireApproval)
                        .orElse(Boolean.TRUE)
                )
                .cancellation(cancellation(from, settings))
                .build();
        if (ProductType.SKIPPER.equals(type)) {
            booking.setDeparture(TransformLocation.getLocation(dto.getDeparture()));
            booking.setConversation(Conversation.create(user, product.getUser()));
        }
        Booking saved = save(booking);
        pushNotifier.bookingChanged(saved, authUser.getId());

        if (StringUtils.hasText(dto.getMessage()) && saved.getConversation() != null) {
            messagingFacade.saveMessage(authUser.getId(), saved.getConversation().getId(), dto.getMessage());
        }

        afterCommit(() -> {
            try {
                user.getCredentials().findContactEmail().ifPresent(email -> {
                    emailFacade.sendBookingRequestUser(email);
                    logger.info("Booking request email sent to user: {}", email);
                });
                if (saved.getProduct().getUser() != null) {
                    saved.getProduct().getUser().getCredentials().findContactEmail().ifPresent(emailFacade::sendBookingRequestBusiness);
                }
            }
            catch (Exception e) {
                logger.error("Could not send email", e);
            }
        });

        ObjectNode response = JsonNodeFactory.instance.objectNode();
        response.put("bookingId", saved.getId());
        response.put("skipPayment", settings.getSkipPayment());
        response.put("requireApproval", saved.getProduct().getAvailability().getRequireApproval());
        return response;
    }

    public BookingResponse approve(AuthUser user, Long bookingId) {
        return changeStatus(user, bookingId, BookStatus.APPROVED, this::capturePayment, emailFacade::sendBookingRequestApprove);
    }

    public BookingResponse reject(AuthUser user, Long bookingId) {
        return changeStatus(user, bookingId, BookStatus.REJECTED, this::voidPayment, emailFacade::sendBookingRequestReject);
    }

    public BookingResponse cancel(AuthUser user, Long bookingId) {
        return changeStatus(user, bookingId, BookStatus.CANCELED, this::voidPayment, emailFacade::sendBookingCanceled);
    }

    private BookingResponse changeStatus(AuthUser actor, Long bookingId, BookStatus status, Consumer<Booking> settlePayment, Consumer<String> notifyCustomer) {
        Booking booking = (actor.isAdmin()
                ? repo.findForUpdateById(bookingId)
                : repo.findForUpdateByIdAndProductUserId(bookingId, actor.getId())
        ).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!booking.getBookStatus().canChangeTo(status)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        if (status == BookStatus.APPROVED) {
            refuseIfDatesTaken(booking);
        }
        settlePayment.accept(booking);
        booking.setBookStatus(status);
        pushNotifier.bookingChanged(booking, actor.getId());

        afterCommit(() -> {
            try {
                booking.getUser().getCredentials().findContactEmail().ifPresent(notifyCustomer);
            }
            catch (Exception e) {
                logger.error("Could not send booking {} email for booking {}", status, bookingId, e);
            }
        });
        return BookingResponse.from(booking, mediaUrls);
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
        if (!succeeds("capture", booking, () -> braintreeGateway.transaction().submitForSettlement(booking.getBraintreeId()))) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY);
        }
        booking.setPaymentStatus(PaymentStatus.PAYMENT_CONFIRMED);
    }

    private void voidPayment(Booking booking) {
        if (!booking.holdsAuthorizedPayment()) {
            return;
        }
        // a refused void is not fatal: an authorization that cannot be voided, such as an expired one, holds no money
        succeeds("void", booking, () -> braintreeGateway.transaction().voidTransaction(booking.getBraintreeId()));
    }

    private boolean succeeds(String action, Booking booking, Supplier<Result<Transaction>> call) {
        String reason;
        try {
            Result<Transaction> result = call.get();
            if (result.isSuccess()) {
                return true;
            }
            reason = result.getMessage();
        }
        catch (BraintreeException e) {
            reason = e.toString();
        }
        logger.warn("Could not {} transaction {} of booking {}: {}", action, booking.getBraintreeId(), booking.getId(), reason);
        return false;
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
            date.minusDays(highSeason ? settings.getHighSeasonPartialRefundDays() : settings.getLowSeasonPartialRefundDays())
        );
    }
}
