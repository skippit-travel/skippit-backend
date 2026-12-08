package com.skippit.service.book;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.skippit.dto.booking.BookingDto;
import com.skippit.dto.booking.CreateBookingDto;
import com.skippit.dto.location.LocationDto;
import com.skippit.feature.messaging.MessagingFacade;
import com.skippit.model.book.BookStatus;
import com.skippit.model.book.Booking;
import com.skippit.model.book.OverviewParams;
import com.skippit.model.product.Product;
import com.skippit.model.product.ProductType;
import com.skippit.security.model.AuthUser;
import com.skippit.service.admin.SkippitSettingsService;
import com.skippit.service.email.EmailFacade;
import com.skippit.service.file.storage.MediaUrls;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

@Service
public class BookingRequestFacade {
    private final Logger logger = LoggerFactory.getLogger(BookingRequestFacade.class);

    private final MediaUrls mediaUrls;
    private final EmailFacade emailFacade;
    private final BookFacade bookFacade;
    private final ProductService productService;
    private final BookingService bookingService;
    private final MessagingFacade messagingFacade;
    private final LocationService locationService;
    private final CancellationFacade cancellationFacade;
    private final SkippitSettingsService skippitSettingsService;

    public BookingRequestFacade(
            MediaUrls mediaUrls,
            EmailFacade emailFacade,
            BookFacade bookFacade,
            ProductService productService,
            BookingService bookingService,
            MessagingFacade messagingFacade,
            LocationService locationService,
            CancellationFacade cancellationFacade,
            SkippitSettingsService skippitSettingsService
    ) {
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

    public ObjectNode overview(Long productId, LocalDate from, LocalDate to, Integer guests, String departure, Locale locale) {
        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(from, to);
        Product product = productService.getAvailableProductForDates(productId, dates);
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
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

        return JsonNodeFactory.instance.objectNode()
                .putPOJO("product", productDto)
                .putPOJO("offer", TransformOffer.toDto(offer))
                .putPOJO("cancellation", TransformCancellation.toDto(cancellation))
                .putPOJO("requestParams", new OverviewParams(from, to, guests, location))
                .put("isHighSeason", BookingUtils.isHighSeason(from))
                .put("requireApproval", product.getAvailability().getRequireApproval());
    }

    public ObjectNode create(AuthUser authUser, CreateBookingDto dto) {
        ProductType type = productService.getType(dto.getProduct());
        List<LocalDate> dates = DateUtils.getDaysRangeStartInclusiveStopExclusive(dto.getFrom(), dto.getTo());
        bookFacade.createBookingChecks(type, authUser.getId(), dto, dates);

        Booking booking = bookFacade.createBooking(type, TransformUser.authToUser(authUser), dto.getProduct(), dto.getGuests(), dto.getDeparture(), dates);
        if (booking == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        if (StringUtils.hasText(dto.getMessage()) && booking.getConversation() != null) {
            messagingFacade.saveMessage(authUser.getId(), booking.getConversation().getId(), dto.getMessage());
        }

        try {
            emailFacade.sendBookingRequestUser(authUser.getUsername());
            if (booking.getProduct().getUser() != null) {
                emailFacade.sendBookingRequestBusiness(booking.getProduct().getUser().getCredentials().getEmail());
            }
            logger.info("Booking request email sent to user: {}", authUser.getUsername());
        }
        catch (Exception e) {
            logger.error("Could not send email", e);
        }

        ObjectNode response = JsonNodeFactory.instance.objectNode();
        response.put("bookingId", booking.getId());
        response.put("skipPayment", skippitSettingsService.settings().getSkipPayment());
        response.put("requireApproval", booking.getProduct().getAvailability().getRequireApproval());
        return response;
    }

    public BookingDto approve(AuthUser user, Long bookingId) {
        return changeStatus(user, bookingId, BookStatus.APPROVED, emailFacade::sendBookingRequestApprove);
    }

    public BookingDto reject(AuthUser user, Long bookingId) {
        return changeStatus(user, bookingId, BookStatus.REJECTED, emailFacade::sendBookingRequestReject);
    }

    public BookingDto cancel(AuthUser user, Long bookingId) {
        return changeStatus(user, bookingId, BookStatus.CANCELED, emailFacade::sendBookingCanceled);
    }

    private BookingDto changeStatus(AuthUser user, Long bookingId, BookStatus status, Consumer<String> notifyCustomer) {
        Booking booking = bookingService.changeStatus(bookingId, user, status)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String customerEmail = booking.getUser().getCredentials().getEmail();
        try {
            notifyCustomer.accept(customerEmail);
        }
        catch (Exception e) {
            logger.error("Could not send booking {} email for booking {}", status, bookingId, e);
        }
        return TransformBooking.toDto(booking, mediaUrls);
    }
}
