package com.tnt.skipper.service.book;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author TnT
 *
 */
@Service(PricingServiceFactory.SPRING_KEY)
public class PricingServiceFactory {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.PricingServiceFactory";

    private static final Map<Class<? extends PricingService>, PricingService> cache = new HashMap<>();

    /**
     * Constructor
     *
     * @param services List of all autowired PricingService
     */
    @Autowired
    private PricingServiceFactory(List<PricingService> services) {
        for ( PricingService service : services ) {
            cache.put(service.getClass(), service);
        }
    }

    /**
     * Get PricingService by class
     *
     * @param clazz The class of the service to get
     * @return The PricingService
     */
    public static PricingService get(Class<? extends PricingService> clazz) {
        return cache.get(clazz);
    }
}
