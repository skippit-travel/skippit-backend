package com.skippit.service.availability;

import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.product.ProductType;
import com.skippit.specifications.availability.AvailabilityDateSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service(GenericAvailabilityService.SPRING_KEY)
public class GenericAvailabilityService implements ProductAvailabilityService {
    public static final String SPRING_KEY = "com.skippit.service.availability.GenericAvailabilityService";

    private final AvailabilityService availabilityService;

    /**
     * Constructor
     *
     * @param availabilityService AvailabilityService
     */
    @Autowired
    public GenericAvailabilityService(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @Override
    public List<ProductType> getTypes() {
        return Arrays.asList(ProductType.CREW, ProductType.SKIPPER, ProductType.YACHT);
    }

    @Override
    public List<AvailabilityDate> fetchAvailability(Long product) {
        Specification<AvailabilityDate> specification = Specification.where(AvailabilityDateSpecification.available(product));
        return availabilityService.findAllDates(specification);
    }

    /**
     * Fetch all available AvailabilityDate for crew for dates.
     * That means:
     * 1. Status is 'AVAILABLE'
     * 2. Validates that number of dates is between min and max allowed for specific crew
     * 3. Only fetch periods that has available dates
     *
     * @param crew Crew to check availability for
     * @param days Days to check for availability
     * @return The found Availability items
     */
    @Override
    public List<AvailabilityDate> check(Long crew, List<LocalDate> days) {

        Specification<AvailabilityDate> specs = Specification.where(AvailabilityDateSpecification.forProduct(crew))
                .and(AvailabilityDateSpecification.validateMinMaxDays(days.size()))
                .and(AvailabilityDateSpecification.isAvailableForDates(days))
                .and(AvailabilityDateSpecification.hasNotBookingForDates(days));

        return availabilityService.findAllDates(specs);
    }
}
