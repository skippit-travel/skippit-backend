package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.specifications.availability.AvailabilitySpec;
import com.tnt.skipper.utils.ListUtils;
import com.tnt.skipper.utils.PricingUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * @author TnT
 */
@Service(BookSkipperService.SPRING_KEY)
public class BookSkipperService implements BookService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.BookSkipperService";

    private final AvailabilityService availabilityService;

    /**
     * Constructor
     *
     * @param availabilityService AvailabilityService
     */
    @Autowired
    public BookSkipperService(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @Override
    public List<Product> getTypes() {
        return Collections.singletonList(Product.SKIPPER);
    }

    /**
     *
     * @param account Account to check availability for
     * @param days Days to check for availability
     * @return The found Availability items
     */
    @Override
    public List<Availability> check(Long account, List<LocalDate> days) {

        Specification<Availability> specs = Specification.where(AvailabilitySpec.isAvailable())
                .and(AvailabilitySpec.forAccount(account))
                .and(AvailabilitySpec.daysRange(days.size()))
                .and(AvailabilitySpec.available(days));

        return availabilityService.findAll(specs);
    }

    /**
     *
     * @param availabilities List of availabilities to calculate cost for
     * @param days List of days
     * @return Calculated cost
     */
    @Override
    public OfferDto calculate(List<Availability> availabilities, List<LocalDate> days) {
        if (ListUtils.isEmpty(availabilities) || ListUtils.isEmpty(days)) return null;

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
