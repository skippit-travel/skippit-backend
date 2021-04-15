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
@Service(PricingServiceFactory.SPRING_KEY)
public class PricingServiceFactory {
    public static final String SPRING_KEY = "com.tnt.skipper.service.book.PricingServiceFactory";

    private static final Map<Product, PricingService> cache = new EnumMap<>(Product.class);

    /**
     * Constructor
     *
     * @param services List of all autowired PricingService
     */
    @Autowired
    private PricingServiceFactory(List<PricingService> services) {
        for ( PricingService service : services ) {
            service.getTypes()
                    .forEach(type -> cache.put(type, service));
        }
    }

    /**
     * Get PricingService by class
     *
     * @param type The class of the service to get
     * @return The PricingService
     */
    public static PricingService get(Product type) {
        return cache.get(type);
    }
}
