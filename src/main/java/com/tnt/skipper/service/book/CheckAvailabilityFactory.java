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
@Service(CheckAvailabilityFactory.SPRING_KEY)
public class CheckAvailabilityFactory {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.CheckAvailabilityFactory";

    private static final Map<Product, CheckAvailabilityService> cache = new EnumMap<>(Product.class);

    /**
     * Constructor
     *
     * @param services List of all autowired CheckAvailabilityServices
     */
    @Autowired
    private CheckAvailabilityFactory(List<CheckAvailabilityService> services) {
        for ( CheckAvailabilityService service : services ) {
            service.getTypes()
                    .forEach(type -> cache.put(type, service));
        }
    }

    /**
     * Get CheckAvailabilityService by class
     *
     * @param type The class of the service to get
     * @return The CheckAvailabilityService
     */
    public static CheckAvailabilityService get(Product type) {
        return cache.get(type);
    }
}
