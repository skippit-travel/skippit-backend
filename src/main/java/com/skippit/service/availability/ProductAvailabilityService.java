package com.skippit.service.availability;

import com.skippit.model.availability.AvailabilityDate;
import com.skippit.model.general.Product;

import java.time.LocalDate;
import java.util.List;

public interface ProductAvailabilityService {
    List<Product> getTypes();
    List<AvailabilityDate> fetchAvailability(Long product);
    List<AvailabilityDate> check(Long product, List<LocalDate> days);
}
