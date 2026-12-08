package com.skippit.service.availability;

import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.product.ProductType;
import com.skippit.specifications.availability.AvailabilityDateSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class GenericAvailabilityService implements ProductAvailabilityService {
    private final AvailabilityService availabilityService;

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

    @Override
    public List<AvailabilityDate> check(Long crew, List<LocalDate> days) {
        Specification<AvailabilityDate> specs = Specification.where(AvailabilityDateSpecification.forProduct(crew))
                .and(AvailabilityDateSpecification.validateMinMaxDays(days.size()))
                .and(AvailabilityDateSpecification.isAvailableForDates(days))
                .and(AvailabilityDateSpecification.hasNotBookingForDates(days));

        return availabilityService.findAllDates(specs);
    }
}
