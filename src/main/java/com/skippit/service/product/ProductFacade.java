package com.skippit.service.product;

import com.skippit.service.product.crew.CrewService;
import org.springframework.stereotype.Service;

@Service
public class ProductFacade {
    private final CrewService crewService;

    public ProductFacade(CrewService crewService) {
        this.crewService = crewService;
    }

    public boolean hasListings(Long userId) {
        return crewService.findAllByUserCount(userId) > 0;
    }
}
