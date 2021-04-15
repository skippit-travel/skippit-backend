package com.tnt.skipper.service.book;

import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.service.availability.AvailabilityService;
import com.tnt.skipper.specifications.availability.AvailabilitySpec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * @author TnT
 */
@Service(BusinessAccountAvailabilityService.SPRING_KEY)
public class BusinessAccountAvailabilityService implements CheckAvailabilityService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.BusinessAccountAvailabilityService";

    private final AvailabilityService availabilityService;

    /**
     * Constructor
     *
     * @param availabilityService AvailabilityService
     */
    @Autowired
    public BusinessAccountAvailabilityService(AvailabilityService availabilityService) {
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

        Specification<Availability> specs = Specification.where(AvailabilitySpec.isActive())
                .and(AvailabilitySpec.forAccount(account))
                .and(AvailabilitySpec.daysRange(days.size()))
                .and(AvailabilitySpec.available(days));

        return availabilityService.findAll(specs);
    }
}
