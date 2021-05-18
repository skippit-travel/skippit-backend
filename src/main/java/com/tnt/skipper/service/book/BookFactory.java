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
@Service(BookFactory.SPRING_KEY)
public class BookFactory {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.BookFactory";

    private static final Map<Product, BookService> cache = new EnumMap<>(Product.class);

    /**
     * Constructor
     *
     * @param services List of all autowired BookService
     */
    @Autowired
    private BookFactory(List<BookService> services) {
        for ( BookService service : services ) {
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
    public static BookService get(Product type) {
        return cache.get(type);
    }
}
