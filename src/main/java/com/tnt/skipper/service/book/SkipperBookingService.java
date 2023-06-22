package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.book.CreateBookingParams;
import com.tnt.skipper.dto.book.CreateSkipperBookingParams;
import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.availability.AvailabilityPeriod;
import com.tnt.skipper.model.base.Status;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.model.order.BookStatus;
import com.tnt.skipper.model.order.Order;
import com.tnt.skipper.model.user.User;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.specifications.availability.AvailabilityPeriodSpecification;
import com.tnt.skipper.transform.TransformProfile;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.utils.PricingUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * @author TnT
 */
@Service(SkipperBookingService.SPRING_KEY)
public class SkipperBookingService implements BookingService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.BookSkipperService";

    private final AvailabilityService availabilityService;

    /**
     * Constructor
     *
     * @param availabilityService AvailabilityService
     */
    @Autowired
    public SkipperBookingService(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @Override
    public List<Product> getTypes() {
        return Collections.singletonList(Product.SKIPPER);
    }

    /**
     * Fetch all AvailabilityPeriod for account that are available.
     * That means:
     * 1. Status is 'AVAILABLE'
     * 2. Validates that number of dates is between min and max allowed for specific account
     * 3. Only fetch periods that has available dates
     *
     * @param account Account to check availability for
     * @param days Days to check for availability
     * @return The found Availability items
     */
    @Override
    public List<AvailabilityPeriod> check(Long account, List<LocalDate> days) {

        Specification<AvailabilityPeriod> specs = Specification.where(AvailabilityPeriodSpecification.isAvailable())
                .and(AvailabilityPeriodSpecification.forAccount(account))
                .and(AvailabilityPeriodSpecification.validateMinMaxDays(days.size()))
                .and(AvailabilityPeriodSpecification.available(days));

        return availabilityService.findAllPeriods(specs);
    }

    /**
     *
     * @param availabilities List of availabilities to calculate cost for
     * @param days List of days
     * @return Calculated cost
     */
    @Override
    public OfferDto calculate(List<AvailabilityPeriod> availabilities, List<LocalDate> days) {
        if (ListUtils.isEmpty(availabilities) || ListUtils.isEmpty(days)) return null;

        long eurocents = PricingUtils.calculatePriceForDates(days, availabilities);
        long commission = PricingUtils.calculateCommission(eurocents);
        long vat = PricingUtils.calculateVat(eurocents + commission);
        long total = eurocents + commission + vat;

        return OfferDto.builder()
                .eurocents(eurocents)
                .commission(commission)
                .vat(vat)
                .total(total)
                .build();
    }

    @Override
    public Order createBooking(User user, CreateBookingParams bookingParams) {
        CreateSkipperBookingParams params = (CreateSkipperBookingParams) bookingParams;
        if (
                params.getAccount() == null ||
                ListUtils.isEmpty(params.getAvailabilities()) ||
                ListUtils.isEmpty(params.getDates())
        )
            return null;

        long eurocents = PricingUtils.calculatePriceForDates(params.getDates(), params.getAvailabilities());
        long commission = PricingUtils.calculateCommission(eurocents);
        long vat = PricingUtils.calculateVat(eurocents + commission);
        long total = eurocents + commission + vat;

        return Order.builder()
                .status(Status.ACTIVE)
                .bookStatus(BookStatus.PAYMENT_PENDING)
                .user(user)
                .account(TransformProfile.get(params.getAccount()))
                .from(params.getDates().stream().min(Comparator.naturalOrder()).orElse(null))
                .to(params.getDates().stream().max(Comparator.naturalOrder()).orElse(null))
                .eurocents(eurocents)
                .commission(commission)
                .vat(vat)
                .total(total)
                .build();
    }
}
