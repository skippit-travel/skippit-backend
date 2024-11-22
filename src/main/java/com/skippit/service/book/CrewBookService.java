package com.skippit.service.book;

import com.skippit.dto.booking.CreateBookingParams;
import com.skippit.dto.booking.CreateProductBookingParams;
import com.skippit.feature.messaging.Conversation;
import com.skippit.model.availability.Availability;
import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.base.Status;
import com.skippit.model.book.*;
import com.skippit.model.product.ProductType;
import com.skippit.model.product.crew.Crew;
import com.skippit.model.user.User;
import com.skippit.service.availability.AvailabilityService;
import com.skippit.service.product.crew.CrewService;
import com.skippit.utils.ListUtils;
import com.skippit.utils.booking.BookingUtils;
import com.skippit.utils.booking.PricingUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * @author TnT
 */
@Service(CrewBookService.SPRING_KEY)
public class CrewBookService implements BookService {
    public static final String SPRING_KEY = "com.skippit.service.book.CrewBookService";

    private final CrewService crewService;
    private final CancellationFacade cancellationFacade;
    private final AvailabilityService availabilityService;

    /**
     * Constructor
     *
     * @param crewService CrewService
     * @param cancellationFacade CancellationFacade
     * @param availabilityService AvailabilityService
     */
    @Autowired
    public CrewBookService(CrewService crewService, CancellationFacade cancellationFacade, AvailabilityService availabilityService) {
        this.crewService = crewService;
        this.cancellationFacade = cancellationFacade;
        this.availabilityService = availabilityService;
    }

    @Override
    public List<ProductType> getTypes() {
        return Collections.singletonList(ProductType.SKIPPER);
    }

    /**
     * Get an offer for skipper
     *
     * @param availabilities List of availabilities to calculate cost for
     * @param days List of days
     * @return Calculated cost
     */
    @Override
    public Offer createOffer(List<AvailabilityDate> availabilities, List<LocalDate> days) {
        if (ListUtils.isEmpty(availabilities) || ListUtils.isEmpty(days)) return null;

        Integer amount = PricingUtils.calculatePriceForDates(days, availabilities);
        Integer commission = PricingUtils.calculateCommission(amount);
        Integer vat = PricingUtils.calculateVat(amount + commission);
        Integer total = amount + commission + vat;

        return Offer.builder()
                .amount(amount)
                .commission(commission)
                .vat(vat)
                .total(total)
                .build();
    }

    /**
     * Create a new booking based on the user and booking parameters.
     *
     * @param user           The user for whom the booking is created.
     * @param bookingParams  The booking parameters.
     * @return Booking
     */
    @Override
    public Booking createBooking(User user, CreateBookingParams bookingParams) {
        CreateProductBookingParams params = (CreateProductBookingParams) bookingParams;
        if (
                params.getProduct() == null ||
                params.getGuests() == null || params.getGuests() < 1 ||
                ListUtils.isEmpty(params.getAvailabilities()) ||
                ListUtils.isEmpty(params.getDates())
        )
            return null;

        Crew crew = crewService.findOne(params.getProduct());
        Integer amount = PricingUtils.calculatePriceForDates(params.getDates(), params.getAvailabilities());
        Integer commission = PricingUtils.calculateCommission(amount);
        Integer vat = PricingUtils.calculateVat(amount + commission);
        Integer total = amount + commission + vat;

        LocalDate from = params.getDates().stream().min(Comparator.naturalOrder()).orElse(null);
        LocalDate to = params.getDates().stream().max(Comparator.naturalOrder()).orElse(null);
        Cancellation cancellation = cancellationFacade.create(from);

        return Booking.builder()
                .status(Status.ACTIVE)
                .productType(ProductType.SKIPPER)
                .bookStatus(BookStatus.APPROVAL_PENDING)
                .paymentStatus(PaymentStatus.PAYMENT_PENDING)
                .user(user)
                .product(crew)
                .from(from)
                .to(to)
                .guests(params.getGuests())
                .offer(new com.skippit.model.book.Offer(amount, commission, vat, total))
                .isHighSeason(BookingUtils.isHighSeason(from))
                .requireApproval(
                    availabilityService.findByProductId(params.getProduct())
                        .map(Availability::getRequireApproval)
                        .orElse(Boolean.TRUE)
                )
                .conversation(Conversation.create(user, crew.getUser()))
                .cancellation(cancellation)
                .build();
    }
}
