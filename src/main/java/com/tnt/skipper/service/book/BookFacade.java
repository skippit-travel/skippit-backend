package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.utils.DateUtils;
import com.tnt.skipper.utils.ListUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
@Service(BookFacade.SPRING_KEY)
public class BookFacade {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.BookFacade";

    /**
     *
     * @param account Account for which to check availability
     * @param from Date from
     * @param to Date to
     * @return The eurocents for {@param account} in {@param from} {@param to}
     */
    public OfferDto checkAvailability(Long account, LocalDate from, LocalDate to) {
        PricingService pricingService = PricingServiceFactory.get(Product.SKIPPER);
        CheckAvailabilityService availabilityService = CheckAvailabilityFactory.get(Product.SKIPPER);

        List<LocalDate> days = DateUtils.getDaysRangeExclusive(from, to);
        List<Availability> availabilities = availabilityService.check(account, days);
        if ( ListUtils.isEmpty(availabilities) ) return null;
        return pricingService.calculate(availabilities, days);
    }
}
