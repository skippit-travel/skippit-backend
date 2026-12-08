package com.skippit.nausys.service;

import com.skippit.nausys.model.NssLocation;
import com.skippit.nausys.repository.NssLocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(propagation= Propagation.REQUIRED)
public class NssLocationService {
    private final NssLocationRepository nssLocationRepository;

    public NssLocationService(NssLocationRepository nssLocationRepository) {
        this.nssLocationRepository = nssLocationRepository;
    }

    public List<NssLocation> getAll() {
        return nssLocationRepository.findAll();
    }

    public List<NssLocation> saveLocations(List<NssLocation> locations) {
        return nssLocationRepository.saveAll(locations);
    }
}
