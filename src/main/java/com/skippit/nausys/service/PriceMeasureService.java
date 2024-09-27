package com.skippit.nausys.service;

import com.skippit.nausys.model.PriceMeasure;
import com.skippit.nausys.repository.PriceMeasureRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service(PriceMeasureService.SPRING_KEY)
public class PriceMeasureService extends AbstractService<PriceMeasure, PriceMeasureRepository>  {
    public static final String SPRING_KEY = "com.skippit.nausys.service.PriceMeasureService";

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
