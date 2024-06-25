package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.book.CreateBookingParams;
import com.tnt.skipper.dto.book.CreateCrewBookingParams;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.feature.messaging.Conversation;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.model.book.BookStatus;
import com.tnt.skipper.model.book.Booking;
import com.tnt.skipper.model.book.PaymentStatus;
import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.service.product.crew.CrewService;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.utils.PricingUtils;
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
    private final AvailabilityService availabilityService;

    /**
     * Constructor
     *
     * @param crewService CrewService
     * @param availabilityService AvailabilityService
     */
    @Autowired
    public CrewBookService(CrewService crewService, AvailabilityService availabilityService) {
        this.crewService = crewService;
        this.availabilityService = availabilityService;
    }

    @Override
    public List<Product> getTypes() {
        return Collections.singletonList(Product.SKIPPER);
    }

    /**
     *
     * @param availabilities List of availabilities to calculate cost for
     * @param days List of days
     * @return Calculated cost
     */
    @Override
    public OfferDto calculate(List<AvailabilityDate> availabilities, List<LocalDate> days) {
        if (ListUtils.isEmpty(availabilities) || ListUtils.isEmpty(days)) return null;

        Integer eurocents = PricingUtils.calculatePriceForDates(days, availabilities);
        Integer commission = PricingUtils.calculateCommission(eurocents);
        Integer vat = PricingUtils.calculateVat(eurocents + commission);
        Integer total = eurocents + commission + vat;

        return OfferDto.builder()
                .eurocents(eurocents)
                .commission(commission)
                .vat(vat)
                .total(total)
                .build();
    }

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

        return Booking.builder()
                .status(Status.ACTIVE)
                .product(Product.SKIPPER)
                .bookStatus(BookStatus.APPROVAL_PENDING)
                .paymentStatus(PaymentStatus.PAYMENT_PENDING)
                .user(user)
                .crew(crew)
                .from(params.getDates().stream().min(Comparator.naturalOrder()).orElse(null))
                .to(params.getDates().stream().max(Comparator.naturalOrder()).orElse(null))
                .guests(params.getGuests())
                .eurocents(eurocents)
                .commission(commission)
                .vat(vat)
                .total(total)
                .requireApproval(
                    availabilityService.findByCrewId(params.getCrew())
                        .map(Availability::getRequireApproval)
                        .orElse(Boolean.TRUE)
                )
                .conversation(Conversation.create(user, crew.getUser().orElse(null)))
                .build();
    }
}
