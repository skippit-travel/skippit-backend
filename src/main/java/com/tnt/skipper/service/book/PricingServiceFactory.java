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
@Service(PricingServiceFactory.SPRING_KEY)
public class PricingServiceFactory {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.PricingServiceFactory";

    private static Map<Class<? extends PricingService>, PricingService> services;

    /**
     * Constructor
     *
     * @param businessAccountPricingService
     */
    @Autowired
    public PricingServiceFactory(BusinessAccountPricingService businessAccountPricingService) {
        services = new HashMap<>();
        services.put(BusinessAccountPricingService.class, businessAccountPricingService);
    }

    /**
     *
     * @param clazz
     * @return
     */
    public static PricingService get(Class<? extends PricingService> clazz) {
        return services.get(clazz);
    }
}
