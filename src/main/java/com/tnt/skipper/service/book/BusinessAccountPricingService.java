package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.utils.PricingUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * @author TnT
 */
@Service(BusinessAccountPricingService.SPRING_KEY)
public class BusinessAccountPricingService implements PricingService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.BusinessAccountPricingService";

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
    public OfferDto calculate(List<Availability> availabilities, List<LocalDate> days) {

        Long eurocents = days
                .stream()
                .map(day -> availabilities
                        .stream()
                        .filter(a -> a.getItems().stream().anyMatch(i -> day.equals(i.getDate())))
                        .findFirst()
                        .map(Availability::getEurocents)
                        .orElse(0L)
                )
                .reduce(0L, Long::sum);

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
}
