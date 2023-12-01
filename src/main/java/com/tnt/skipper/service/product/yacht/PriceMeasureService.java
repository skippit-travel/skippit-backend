package com.tnt.skipper.service.product.yacht;

import com.tnt.skipper.model.product.yacht.PriceMeasure;
import com.tnt.skipper.repository.product.yacht.PriceMeasureRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service(PriceMeasureService.SPRING_KEY)
public class PriceMeasureService extends AbstractService<PriceMeasure, PriceMeasureRepository>  {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.yacht.PriceMeasureService";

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
