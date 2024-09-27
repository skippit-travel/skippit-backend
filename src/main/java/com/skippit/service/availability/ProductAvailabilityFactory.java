package com.skippit.service.availability;

import com.skippit.model.product.ProductType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * @author TnT
 */
@Service(ProductAvailabilityFactory.SPRING_KEY)
public class ProductAvailabilityFactory {
    public static final String SPRING_KEY = "com.skippit.service.availability.ProductAvailabilityFactory";

    private static final Map<ProductType, ProductAvailabilityService> cache = new EnumMap<>(ProductType.class);

    /**
     * Constructor
     *
     * @param services List of all autowired ProductAvailabilityService
     */
    @Autowired
    private ProductAvailabilityFactory(List<ProductAvailabilityService> services) {
        for ( ProductAvailabilityService service : services ) {
            service.getTypes()
                    .forEach(type -> cache.put(type, service));
        }
    }

    /**
     * Get BookService by class
     *
     * @param type The class of the service to get
     * @return The ProductAvailabilityService
     */
    public static ProductAvailabilityService get(ProductType type) {
        return cache.get(type);
    }
}
