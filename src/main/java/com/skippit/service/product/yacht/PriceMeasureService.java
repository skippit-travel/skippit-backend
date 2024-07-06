package com.skippit.service.product.yacht;

import com.skippit.model.product.yacht.PriceMeasure;
import com.skippit.repository.product.yacht.PriceMeasureRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service(PriceMeasureService.SPRING_KEY)
public class PriceMeasureService extends AbstractService<PriceMeasure, PriceMeasureRepository>  {
    public static final String SPRING_KEY = "com.skippit.service.product.yacht.PriceMeasureService";

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     */
    @Autowired
    protected PriceMeasureService(PriceMeasureRepository repo) {
        super(repo);
    }
}
