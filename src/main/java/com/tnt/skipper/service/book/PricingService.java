package com.tnt.skipper.service.book;

import com.tnt.skipper.model.availability.Availability;

import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author TnT
 *
 */
public interface PricingService {
    Long calculate(List<Availability> availabilities, List<LocalDate> days);
}
