package com.tnt.skipper.service.availability;

import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.general.Product;
import com.tnt.skipper.specifications.availability.AvailabilityDateSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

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
}
