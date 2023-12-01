package com.tnt.skipper.service.product.yacht;

import com.tnt.skipper.model.product.yacht.ExtraService;
import com.tnt.skipper.repository.product.yacht.ExtraServiceRepository;
import com.tnt.skipper.service.AbstractGenericService;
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
