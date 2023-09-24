package com.tnt.skipper.service.availability;

import com.tnt.skipper.model.availability.AvailabilityDate;
import com.tnt.skipper.model.availability.AvailabilityPeriod;
import com.tnt.skipper.model.general.Product;

import java.time.LocalDate;
import java.util.List;

public interface ProductAvailabilityService {
    List<Product> getTypes();
    List<AvailabilityDate> fetchAvailability(Long product);
    List<AvailabilityPeriod> check(Long product, List<LocalDate> days);
}
