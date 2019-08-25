package com.tnt.skipper.service.book;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author TnT
 *
 */
@Service(CheckAvailabilityFactory.SPRING_KEY)
public class CheckAvailabilityFactory {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.CheckAvailabilityFactory";

    private static Map<Class<? extends CheckAvailabilityService>, CheckAvailabilityService> services;

    /**
     * Constructor
     *
     * @param checkAvailabilityService
     */
    @Autowired
    public CheckAvailabilityFactory(CheckAvailabilityService checkAvailabilityService) {
        services = new HashMap<>();
        services.put(CheckAvailabilityService.class, checkAvailabilityService);
    }

    /**
     *
     * @param clazz
     * @return
     */
    public static CheckAvailabilityService get(Class<? extends CheckAvailabilityService> clazz) {
        return services.get(clazz);
    }
}
