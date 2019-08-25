package com.tnt.skipper.service.book;

import com.tnt.skipper.model.availability.Availability;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
@Service(BusinessAccountPricingService.SPRING_KEY)
public class BusinessAccountPricingService implements PricingService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.BusinessAccountPricingService";

    /**
     *
     * @param availabilities
     * @param days
     * @return
     */
    @Override
    public Long calculate(List<Availability> availabilities, List<LocalDate> days) {

        List<Long> prices = new ArrayList<>();
        for ( LocalDate day : days ) {
            availabilities
                    .stream()
                    .filter(a -> a.getItems().stream().anyMatch(i -> day.equals(i.getDate())))
                    .findFirst()
                    .ifPresent(a -> prices.add(a.getEurocents()));
        }

        return prices
                .stream()
                .reduce(0L, Long::sum);
    }
}
