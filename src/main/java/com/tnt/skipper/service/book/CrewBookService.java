package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.booking.CreateBookingParams;
import com.tnt.skipper.dto.booking.CreateCrewBookingParams;
import com.tnt.skipper.feature.messaging.Conversation;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.book.*;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.utils.booking.BookingUtils;
import com.tnt.skipper.utils.booking.PricingUtils;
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
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.CrewBookService";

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
    public List<Product> getTypes() {
        return Collections.singletonList(Product.SKIPPER);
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

        Integer eurocents = PricingUtils.calculatePriceForDates(days, availabilities);
        Integer commission = PricingUtils.calculateCommission(eurocents);
        Integer vat = PricingUtils.calculateVat(eurocents + commission);
        Integer total = eurocents + commission + vat;

        return Offer.builder()
                .eurocents(eurocents)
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
        CreateCrewBookingParams params = (CreateCrewBookingParams) bookingParams;
        if (
                params.getCrew() == null ||
                params.getGuests() == null || params.getGuests() < 1 ||
                ListUtils.isEmpty(params.getAvailabilities()) ||
                ListUtils.isEmpty(params.getDates())
        )
            return null;

        Crew crew = crewService.findOne(params.getCrew());
        Integer eurocents = PricingUtils.calculatePriceForDates(params.getDates(), params.getAvailabilities());
        Integer commission = PricingUtils.calculateCommission(eurocents);
        Integer vat = PricingUtils.calculateVat(eurocents + commission);
        Integer total = eurocents + commission + vat;

        LocalDate from = params.getDates().stream().min(Comparator.naturalOrder()).orElse(null);
        LocalDate to = params.getDates().stream().max(Comparator.naturalOrder()).orElse(null);
        Cancellation cancellation = cancellationFacade.create(from);

        return Booking.builder()
                .status(Status.ACTIVE)
                .product(Product.SKIPPER)
                .bookStatus(BookStatus.APPROVAL_PENDING)
                .paymentStatus(PaymentStatus.PAYMENT_PENDING)
                .user(user)
                .crew(crew)
                .from(from)
                .to(to)
                .guests(params.getGuests())
                .offer(new com.tnt.skipper.model.book.Offer(eurocents, commission, vat, total))
                .isHighSeason(BookingUtils.isHighSeason(from))
                .requireApproval(
                    availabilityService.findByCrewId(params.getCrew())
                        .map(Availability::getRequireApproval)
                        .orElse(Boolean.TRUE)
                )
                .conversation(Conversation.create(user, crew.getUser().orElse(null)))
                .cancellation(cancellation)
                .build();
    }
}
