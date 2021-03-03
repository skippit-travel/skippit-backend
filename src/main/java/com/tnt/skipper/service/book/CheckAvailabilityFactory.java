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
@Service(CheckAvailabilityFactory.SPRING_KEY)
public class CheckAvailabilityFactory {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.CheckAvailabilityFactory";

    private static final Map<Class<? extends CheckAvailabilityService>, CheckAvailabilityService> cache = new HashMap<>();

    /**
     * Constructor
     *
     * @param services List of all autowired CheckAvailabilityServices
     */
    @Autowired
    private CheckAvailabilityFactory(List<CheckAvailabilityService> services) {
        for ( CheckAvailabilityService service : services ) {
            cache.put(service.getClass(), service);
        }
    }

    /**
     * Get CheckAvailabilityService by class
     *
     * @param clazz The class of the service to get
     * @return The CheckAvailabilityService
     */
    public static CheckAvailabilityService get(Class<? extends CheckAvailabilityService> clazz) {
        return cache.get(clazz);
    }
}
