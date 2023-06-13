package com.tnt.skipper.service.product;

import com.tnt.skipper.model.product.ExtraService;
import com.tnt.skipper.repository.product.ExtraServiceRepository;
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
