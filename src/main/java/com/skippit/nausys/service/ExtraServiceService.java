package com.skippit.nausys.service;

import com.skippit.nausys.model.ExtraService;
import com.skippit.nausys.repository.ExtraServiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(propagation= Propagation.REQUIRED)
public class ExtraServiceService {
    private final ExtraServiceRepository extraServiceRepository;

    protected ExtraServiceService(ExtraServiceRepository extraServiceRepository) {
        this.extraServiceRepository = extraServiceRepository;
    }

    public List<ExtraService> save(List<ExtraService> services) {
        return extraServiceRepository.saveAll(services);
    }
}
