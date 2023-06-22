package com.tnt.skipper.service.book;

import com.tnt.skipper.model.general.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * @author TnT
 */
@Service(BookingServiceFactory.SPRING_KEY)
public class BookingServiceFactory {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.BookFactory";

    private static final Map<Product, BookingService> cache = new EnumMap<>(Product.class);

    /**
     * Constructor
     *
     * @param services List of all autowired BookService
     */
    @Autowired
    private BookingServiceFactory(List<BookingService> services) {
        for ( BookingService service : services ) {
            service.getTypes()
                    .forEach(type -> cache.put(type, service));
        }
    }

    /**
     * Get BookService by class
     *
     * @param type The class of the service to get
     * @return The CheckAvailabilityService
     */
    public static BookingService get(Product type) {
        return cache.get(type);
    }
}
