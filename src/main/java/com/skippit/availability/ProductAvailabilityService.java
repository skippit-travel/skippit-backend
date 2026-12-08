package com.skippit.availability;

import com.skippit.product.ProductType;

import java.time.LocalDate;
import java.util.List;

public interface ProductAvailabilityService {
    List<ProductType> getTypes();
    List<AvailabilityDate> fetchAvailability(Long product);
    List<AvailabilityDate> check(Long product, List<LocalDate> days);
}
