package com.skippit.availability;

import com.skippit.common.Trip;
import com.skippit.product.ProductType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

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
        Specification<AvailabilityDate> specification = AvailabilityDateSpecification.available(product);
        return availabilityService.findAllDates(specification);
    }

    @Override
    public List<AvailabilityDate> pricedDates(Long product, Trip trip) {
        return availabilityService.findAllDates(AvailabilityDateSpecification.forProduct(product).and(AvailabilityDateSpecification.within(trip)));
    }
}
