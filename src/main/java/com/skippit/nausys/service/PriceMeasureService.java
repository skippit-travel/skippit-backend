package com.skippit.nausys.service;

import com.skippit.nausys.model.PriceMeasure;
import com.skippit.nausys.repository.PriceMeasureRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

@Service
public class PriceMeasureService extends AbstractService<PriceMeasure, PriceMeasureRepository>  {
    protected PriceMeasureService(PriceMeasureRepository repo) {
        super(repo);
    }
}
