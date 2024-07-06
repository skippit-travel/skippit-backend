package com.skippit.service.product.yacht;

import com.skippit.model.product.yacht.ExtraService;
import com.skippit.repository.product.yacht.ExtraServiceRepository;
import com.skippit.service.AbstractGenericService;
import org.springframework.stereotype.Service;

@Service
public class ExtraServiceService extends AbstractGenericService<ExtraService, ExtraServiceRepository> {

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     */
    protected ExtraServiceService(ExtraServiceRepository repo) {
        super(repo);
    }
}
