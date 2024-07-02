package com.tnt.skipper.service.product;

import com.tnt.skipper.service.product.crew.CrewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service(ProductFacade.SPRING_KEY)
public class ProductFacade {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.ProductFacade";

    private final CrewService crewService;

    /**
     * Constructor
     *
     * @param crewService CrewService
     */
    @Autowired
    public ProductFacade(CrewService crewService) {
        this.crewService = crewService;
    }

    /**
     * Checks if a user has any listings.
     *
     * @param userId The ID of the user
     * @return boolean
     */
    public boolean hasListings(Long userId) {
        return crewService.findAllByUserCount(userId) > 0;
    }
}
