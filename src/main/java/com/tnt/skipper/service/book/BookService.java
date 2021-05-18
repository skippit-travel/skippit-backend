package com.tnt.skipper.service.book;

import com.tnt.skipper.dto.book.OfferDto;
import com.tnt.skipper.model.availability.Availability;
import com.tnt.skipper.model.general.Product;

import java.time.LocalDate;
import java.util.List;

/**
 * @author TnT
 */
public interface BookService {
	List<Product> getTypes();
	List<Availability> check(Long account, List<LocalDate> days);
	OfferDto calculate(List<Availability> availabilities, List<LocalDate> days);
}
