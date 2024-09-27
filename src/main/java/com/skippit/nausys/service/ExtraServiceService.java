package com.skippit.nausys.service;

import com.skippit.nausys.model.ExtraService;
import com.skippit.nausys.repository.ExtraServiceRepository;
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
