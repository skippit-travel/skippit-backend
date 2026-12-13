package com.skippit.availability;

import com.skippit.common.Trip;
import com.skippit.product.ProductType;

import java.util.List;

public interface ProductAvailabilityService {
    List<ProductType> getTypes();
    List<AvailabilityDate> fetchAvailability(Long product);
    List<AvailabilityDate> pricedDates(Long product, Trip trip);
}
