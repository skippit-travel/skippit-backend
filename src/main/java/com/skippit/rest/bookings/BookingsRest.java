package com.skippit.rest.bookings;

import com.skippit.service.file.storage.MediaUrls;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.skippit.dto.booking.BookingDto;
import com.skippit.dto.booking.CreateBookingDto;
import com.skippit.dto.location.LocationDto;
import com.skippit.dto.product.crew.UserInfoDto;
import com.skippit.feature.messaging.MessagingFacade;
import com.skippit.model.book.BookStatus;
import com.skippit.model.book.Booking;
import com.skippit.model.book.OverviewParams;
import com.skippit.model.product.Product;
import com.skippit.model.product.ProductType;
import com.skippit.model.user.User;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.service.admin.SkippitSettingsService;
import com.skippit.service.book.BookFacade;
import com.skippit.service.book.BookingService;
import com.skippit.service.book.CancellationFacade;
import com.skippit.service.email.EmailFacade;
import com.skippit.service.location.LocationService;
import com.skippit.service.product.ProductService;
import com.skippit.transform.TransformUser;
import com.skippit.transform.booking.TransformBooking;
import com.skippit.transform.booking.TransformCancellation;
import com.skippit.transform.booking.TransformOffer;
import com.skippit.transform.location.TransformLocation;
import com.skippit.transform.product.TransformProduct;
import com.skippit.utils.DateUtils;
import com.skippit.utils.booking.BookingUtils;
import com.skippit.utils.booking.BookingsRestError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 *
 * @author TnT
 *
 */
@RestController
@RequestMapping(value = "${skippit.rest.api-url}/bookings")
public class BookingsRest {
    private final MediaUrls mediaUrls;

    private final Logger logger = LoggerFactory.getLogger(BookingsRest.class);

    private final EmailFacade emailFacade;
    private final BookFacade bookFacade;
    private final ProductService productService;
    private final BookingService bookingService;
    private final MessagingFacade messagingFacade;
    private final LocationService locationService;
    private final CancellationFacade cancellationFacade;
    private final SkippitSettingsService skippitSettingsService;
    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Constructor
     *
     * @param emailFacade EmailFacade
     * @param bookFacade CrewBookFacade
     * @param productService ProductService
     * @param bookingService BookingService
     * @param messagingFacade MessagingFacade
     * @param locationService LocationService
     * @param cancellationFacade CancellationFacade
     * @param skippitSettingsService SkippitSettingsService
     */
    @Autowired
    public BookingsRest(
            EmailFacade emailFacade,
            BookFacade bookFacade,
            ProductService productService,
            BookingService bookingService,
            MessagingFacade messagingFacade,
            LocationService locationService,
            CancellationFacade cancellationFacade,
            SkippitSettingsService skippitSettingsService
    , MediaUrls mediaUrls) {
        this.mediaUrls = mediaUrls;
        this.emailFacade = emailFacade;
        this.bookFacade = bookFacade;
        this.productService = productService;
        this.bookingService = bookingService;
        this.messagingFacade = messagingFacade;
        this.locationService = locationService;
        this.cancellationFacade = cancellationFacade;
        this.skippitSettingsService = skippitSettingsService;
    }

    /**
     *
     * @param productId Product to get
     * @param from Date from
     * @param to Date to
     * @return The response
     */
    @GetMapping("/overview")
    public ResponseEntity<ObjectNode> overview(
            @RequestParam("product") Long productId,
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,
            @RequestParam(required = false) Integer guests,
//            @RequestParam(required = false) Long departure,
            @RequestParam(required = false) String departure,
            @RequestParam(name = "locale", required = false) String localeString
    ) {

        Locale locale = StringUtils.hasText(localeString) ? Locale.of(localeString) : Locale.ENGLISH;
        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(from, to);
        Product product = productService.getAvailableProductForDates(productId, dates);
        if ( product == null ) {
            return ResponseEntity.notFound().build();
        }

        var productDto = TransformProduct.toTeaser(product, mediaUrls);
        var offer = bookFacade.createOffer(product.getDiscriminator(), productId, dates);
        var cancellation = cancellationFacade.create(from);
        LocationDto location = null;
        if (departure != null) {
            location = locationService.findLocationByCode(departure)
                    .map(loc -> TransformLocation.toDto(loc, locale, TransformLocation.PUBLIC_LOCATION_OPTIONS))
                    .orElse(null);
        }

        ObjectNode response = mapper.createObjectNode()
                .putPOJO("product", productDto)
                .putPOJO("offer", TransformOffer.toDto(offer))
                .putPOJO("cancellation", TransformCancellation.toDto(cancellation))
                .putPOJO("requestParams", new OverviewParams(from, to, guests, location))
                .put("isHighSeason", BookingUtils.isHighSeason(from))
                .put("requireApproval", product.getAvailability().getRequireApproval());

        return ResponseEntity.ok(response);
    }

    /**
     *
     * @param authUser Logged in user
     * @param dto Booking to be created
     * @return The response
     */
    @PostMapping
    public ResponseEntity<ObjectNode> create(@CurrentUser AuthUser authUser, @RequestBody CreateBookingDto dto) {

        ProductType type = productService.getType(dto.getProduct());
        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(dto.getFrom(), dto.getTo());
//        var product = productService.getAvailableProductForDates(dto.getProduct(), dates);
//        if ( product == null ) {
//            return ResponseEntity
//                    .notFound()
//                    .build();
//        }
//
//        // If product owner is the same with currently logged-in user,
//        // we cannot allow to book themselves
//        var isTryingToBookSelf = user.getId().equals(
//            Optional.ofNullable(product.getUser())
//                .map(User::getId)
//                .orElse(null)
//        );
//        if (isTryingToBookSelf) {
//            return ResponseEntity
//                    .status(HttpStatus.FORBIDDEN)
//                    .build();
//        }

        // Do before book checks
        Optional<BookingsRestError> error = bookFacade.createBookingChecks(type, authUser.getId(), dto, dates);
        if (error.isPresent()) {
            if (error.filter(BookingsRestError.PRODUCT_NOT_AVAILABLE::equals).isPresent()) {
                return ResponseEntity.notFound().build();
            }
            else if (error.filter(BookingsRestError.TRYING_TO_BOOK_SELF::equals).isPresent()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            else if (error.filter(BookingsRestError.REQUEST_PARAMS_ERRORS::equals).isPresent()) {
                return ResponseEntity.badRequest().build();
            }
            return ResponseEntity.internalServerError().build();
        }

        // Create and save the booking
        User user = TransformUser.authToUser(authUser);
        Booking booking = bookFacade.createBooking(type, user, dto.getProduct(), dto.getGuests(), dto.getDeparture(), dates);
        if (booking == null) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }

        // Send the message
        if (StringUtils.hasText(dto.getMessage()) && booking.getConversation() != null) {
            messagingFacade.saveMessage(authUser.getId(), booking.getConversation().getId(), dto.getMessage());
        }

        try {
            // Send the request booking emails
            emailFacade.sendBookingRequestUser(authUser.getUsername());
            if (booking.getProduct().getUser() != null) {
                emailFacade.sendBookingRequestBusiness(booking.getProduct().getUser().getCredentials().getEmail());
            }
            logger.info("Booking request email sent to user: {}", authUser.getUsername());
        }
        catch (Exception e) {
            logger.error("Could not send email", e);
        }

        // Prepare and send response
        ObjectNode response = mapper.createObjectNode();
        response.put("bookingId", booking.getId());
        response.put("skipPayment", skippitSettingsService.settings().getSkipPayment());
        response.put("requireApproval", booking.getProduct().getAvailability().getRequireApproval());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Get a booking by id for logged-in user
     *
     * @param user Logged in user
     * @param bookingId Booking id
     * @return ResponseEntity<BookingDto>
     */
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingDto> get(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        Optional<Booking> booking = bookingService.findByIdForUser(bookingId, user.getId());
        return booking.map(mediaItem -> TransformBooking.toBookingDetails(mediaItem, mediaUrls))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Retrieves the user information for a specific booking.
     *
     * @param user The authenticated user making the request.
     * @param bookingId The ID of the booking to retrieve the user information for.
     * @return ResponseEntity<UserInfoDto>
     */
    @GetMapping("/{bookingId}/me-info")
    public ResponseEntity<UserInfoDto> getMeInfo(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        Optional<Booking> booking = bookingService.findByIdAndProductUser(bookingId, user.getId());
        return ResponseEntity.ok(
            UserInfoDto.builder()
                .isBusiness(booking.isPresent())
                .build()
        );
    }

    /**
     * Approve the booking with id
     *
     * @param user AuthUser
     * @param bookingId Long
     * @return Void
     */
    @PutMapping("/{bookingId}/approve")
    public ResponseEntity<BookingDto> approve(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        if (user.isAdmin() || user.isBusiness()) {
            bookingService.updateBookingStatus(bookingId, BookStatus.APPROVED);

            try {
                // Send the booking approve email
                emailFacade.sendBookingRequestApprove(user.getUsername());
                logger.info("Booking approve email sent to user: {}", user.getUsername());
            }
            catch (Exception e) {
                logger.error("Could not send booking approve email");
                e.printStackTrace();
            }

            return ResponseEntity.ok(TransformBooking.toDto(bookingService.findOne(bookingId), mediaUrls));
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    /**
     * Reject booking with id
     *
     * @param user AuthUser
     * @param bookingId Long
     * @return Void
     */
    @PutMapping("/{bookingId}/reject")
    public ResponseEntity<BookingDto> reject(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        if (user.isAdmin() || user.isBusiness()) {
            bookingService.updateBookingStatus(bookingId, BookStatus.REJECTED);

            try {
                // Send the booking reject email
                emailFacade.sendBookingRequestReject(user.getUsername());
                logger.info("Booking reject email sent to user: {}", user.getUsername());
            }
            catch (Exception e) {
                logger.error("Could not send booking reject email");
                e.printStackTrace();
            }

            return ResponseEntity.ok(TransformBooking.toDto(bookingService.findOne(bookingId), mediaUrls));
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    /**
     * Cancel booking with id
     *
     * @param user AuthUser
     * @param bookingId Long
     * @return Void
     */
    @PutMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingDto> cancel(@CurrentUser AuthUser user, @PathVariable Long bookingId) {
        if (user.isAdmin() || user.isBusiness()) {
            bookingService.updateBookingStatus(bookingId, BookStatus.CANCELED);

            try {
                // Send the booking canceled email
                emailFacade.sendBookingCanceled(user.getUsername());
                logger.info("Booking canceled email sent to user: {}", user.getUsername());
            }
            catch (Exception e) {
                logger.error("Could not send booking canceled email");
                e.printStackTrace();
            }

            return ResponseEntity.ok(TransformBooking.toDto(bookingService.findOne(bookingId), mediaUrls));
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }
}
