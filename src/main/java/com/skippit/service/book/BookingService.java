package com.skippit.service.book;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.skippit.dto.booking.BookingDetailsResponse;
import com.skippit.dto.booking.BookingResponse;
import com.skippit.dto.booking.CancellationResponse;
import com.skippit.dto.booking.OfferResponse;
import com.skippit.dto.booking.CreateBookingDto;
import com.skippit.dto.filters.PageFilters;
import com.skippit.dto.location.LocationResponse;
import com.skippit.dto.product.ProductTeaserResponse;
import com.skippit.feature.messaging.Conversation;
import com.skippit.feature.messaging.MessagingFacade;
import com.skippit.model.admin.SkippitSettings;
import com.skippit.model.availability.Availability;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.base.Status;
import com.skippit.model.book.*;
import com.skippit.model.product.Product;
import com.skippit.model.product.ProductType;
import com.skippit.model.user.User;
import com.skippit.repository.book.BookingRepository;
import com.skippit.security.model.AuthUser;
import com.skippit.service.AbstractService;
import com.skippit.service.admin.SkippitSettingsService;
import com.skippit.service.availability.AvailabilityService;
import com.skippit.service.availability.GenericAvailabilityService;
import com.skippit.service.email.EmailFacade;
import com.skippit.service.file.storage.MediaUrls;
import com.skippit.service.location.LocationService;
import com.skippit.service.product.ProductService;
import com.skippit.specifications.BookingsSpecs;
import com.skippit.transform.TransformUser;
import com.skippit.transform.location.TransformLocation;
import com.skippit.utils.ActiveTimezones;
import com.skippit.utils.DateUtils;
import com.skippit.utils.ListUtils;
import com.skippit.utils.RepositoryUtils;
import com.skippit.validation.groups.booking.CreateBookingSkipperValidation;
import com.skippit.validation.groups.booking.CreateBookingYachtValidation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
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

@Service
public class BookingService extends AbstractService<Booking, BookingRepository> {
    private final Logger logger = LoggerFactory.getLogger(BookingService.class);

    private final Validator validator;
    private final MediaUrls mediaUrls;
    private final EmailFacade emailFacade;
    private final ProductService productService;
    private final MessagingFacade messagingFacade;
    private final LocationService locationService;
    private final AvailabilityService availabilityService;
    private final SkippitSettingsService skippitSettingsService;
    private final GenericAvailabilityService genericAvailabilityService;

    public BookingService(
            BookingRepository repo,
            Validator validator,
            MediaUrls mediaUrls,
            EmailFacade emailFacade,
            ProductService productService,
            MessagingFacade messagingFacade,
            LocationService locationService,
            AvailabilityService availabilityService,
            SkippitSettingsService skippitSettingsService,
            GenericAvailabilityService genericAvailabilityService
    ) {
        super(repo);
        this.validator = validator;
        this.mediaUrls = mediaUrls;
        this.emailFacade = emailFacade;
        this.productService = productService;
        this.messagingFacade = messagingFacade;
        this.locationService = locationService;
        this.availabilityService = availabilityService;
        this.skippitSettingsService = skippitSettingsService;
        this.genericAvailabilityService = genericAvailabilityService;
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> findForUser(Long userId, Pageable pageable) {
        return repo.findAllByUserId(userId, pageable)
                .map(booking -> BookingResponse.from(booking, mediaUrls));
    }

    @Transactional(readOnly = true)
    public Page<BookingResponse> findForUser(Long userId, PageFilters pageFilters, String quickFilter, @Nullable String[] sort) {
        LocalDate now = DateUtils.nowZoned(ActiveTimezones.EUROPE_ATHENS);
        Specification<Booking> specs = Specification.where(BookingsSpecs.forProductUser(userId));
        if ("pending".equals(quickFilter)) {
            specs = specs.and(BookingsSpecs.pendingApproval(now));
        }
        else if ("current".equals(quickFilter)) {
            specs = specs.and(BookingsSpecs.current(now));
        }
        else if ("upcoming".equals(quickFilter)) {
            specs = specs.and(BookingsSpecs.upcoming(now));
        }

        Pageable pageable = PageRequest.of(pageFilters.getPage(), pageFilters.getSize(), RepositoryUtils.getOrderList(sort));
        return repo
                .findAll(specs, pageable)
                .map(mediaItem -> BookingResponse.from(mediaItem, mediaUrls));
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
                .putPOJO("requestParams", new OverviewParams(from, to, guests, location))
                .put("isHighSeason", isHighSeason(from, settings))
                .put("requireApproval", product.getAvailability().getRequireApproval());
    }

    public ObjectNode create(AuthUser authUser, CreateBookingDto dto) {
        ProductType type = productService.getType(dto.getProduct());
        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(dto.getFrom(), dto.getTo());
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
        User user = TransformUser.authToUser(authUser);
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
                .to(Collections.max(dates))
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

        if (StringUtils.hasText(dto.getMessage()) && saved.getConversation() != null) {
            messagingFacade.saveMessage(authUser.getId(), saved.getConversation().getId(), dto.getMessage());
        }

        afterCommit(() -> {
            try {
                emailFacade.sendBookingRequestUser(authUser.getUsername());
                if (saved.getProduct().getUser() != null) {
                    emailFacade.sendBookingRequestBusiness(saved.getProduct().getUser().getCredentials().getEmail());
                }
                logger.info("Booking request email sent to user: {}", authUser.getUsername());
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
        return changeStatus(user, bookingId, BookStatus.APPROVED, emailFacade::sendBookingRequestApprove);
    }

    public BookingResponse reject(AuthUser user, Long bookingId) {
        return changeStatus(user, bookingId, BookStatus.REJECTED, emailFacade::sendBookingRequestReject);
    }

    public BookingResponse cancel(AuthUser user, Long bookingId) {
        return changeStatus(user, bookingId, BookStatus.CANCELED, emailFacade::sendBookingCanceled);
    }

    private BookingResponse changeStatus(AuthUser actor, Long bookingId, BookStatus status, Consumer<String> notifyCustomer) {
        Booking booking = (actor.isAdmin()
                ? repo.findById(bookingId)
                : repo.findByIdAndProductUserId(bookingId, actor.getId())
        ).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        booking.setBookStatus(status);

        afterCommit(() -> {
            String customerEmail = booking.getUser().getCredentials().getEmail();
            try {
                notifyCustomer.accept(customerEmail);
            }
            catch (Exception e) {
                logger.error("Could not send booking {} email for booking {}", status, bookingId, e);
            }
        });
        return BookingResponse.from(booking, mediaUrls);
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
