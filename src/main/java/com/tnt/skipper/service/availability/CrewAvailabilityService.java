package com.tnt.skipper.service.availability;

import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.availability.AvailabilityPeriod;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.specifications.availability.AvailabilityDateSpecification;
import com.tnt.skipper.specifications.availability.AvailabilityPeriodSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service(CrewAvailabilityService.SPRING_KEY)
public class CrewAvailabilityService implements ProductAvailabilityService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.availability.CrewAvailabilityService";

    private final AvailabilityService availabilityService;

    /**
     * Constructor
     *
     * @param availabilityService AvailabilityService
     */
    @Autowired
    public CrewAvailabilityService(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @Override
    public List<Product> getTypes() {
        return Arrays.asList(Product.CREW, Product.SKIPPER);
    }

    @Override
    public List<AvailabilityDate> fetchAvailability(Long product) {
        Specification<AvailabilityDate> specification = Specification.where(AvailabilityDateSpecification.available(product));
        return availabilityService.findAllDates(specification);
    }

    /**
     * Fetch all available AvailabilityPeriod for account for dates.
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
}
