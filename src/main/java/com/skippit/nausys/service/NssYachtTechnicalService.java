package com.skippit.nausys.service;

import com.skippit.nausys.model.NssSailType;
import com.skippit.nausys.model.NssSteeringType;
import com.skippit.nausys.repository.NssSailTypeRepository;
import com.skippit.nausys.repository.NssSteeringTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service(NssYachtTechnicalService.SPRING_KEY)
@Transactional(propagation=Propagation.REQUIRED)
public class NssYachtTechnicalService {
    public static final String SPRING_KEY = "com.skippit.nausys.service.NssYachtTechnicalService";

    private final NssSailTypeRepository nssSailTypeRepository;
    private final NssSteeringTypeRepository nssSteeringTypeRepository;

    public NssYachtTechnicalService(
            NssSailTypeRepository nssSailTypeRepository,
            NssSteeringTypeRepository nssSteeringTypeRepository
    ) {
        this.nssSailTypeRepository = nssSailTypeRepository;
        this.nssSteeringTypeRepository = nssSteeringTypeRepository;
    }

    public List<NssSailType> saveSailTypes(List<NssSailType> sailTypes) {
        return nssSailTypeRepository.saveAll(sailTypes);
    }

    public List<NssSteeringType> saveSteeringTypes(List<NssSteeringType> steeringTypes) {
        return nssSteeringTypeRepository.saveAll(steeringTypes);
    }
}
