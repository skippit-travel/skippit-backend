package com.tnt.skipper.service.book;

import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.utils.DateUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Service(BookFacade.SPRING_KEY)
public class BookFacade {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.BookFacade";

    /**
     *
     * @param account
     * @param from
     * @param to
     * @return
     */
    public Long checkAvailability(Long account, LocalDate from, LocalDate to) {
        PricingService pricingService = PricingServiceFactory.get(BusinessAccountPricingService.class);
        CheckAvailabilityService availabilityService = CheckAvailabilityFactory.get(CheckAvailabilityService.class);

        List<LocalDate> days = DateUtils.getDaysRangeExclusive(from, to);
        List<Availability> availabilities = availabilityService.check(account, days);
        Long eurocents = pricingService.calculate(availabilities, days);

        return eurocents;
    }
}
