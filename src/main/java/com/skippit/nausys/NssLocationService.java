package com.skippit.nausys;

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

    @Transactional(readOnly = true)
    public List<AdminNausysLocationDto> findAllForAdmin() {
        return nssLocationRepository.findAll()
                .stream()
                .map(location -> new AdminNausysLocationDto(location.getNausysId(), location.getName().getTextEN()))
                .toList();
    }

    public List<NssLocation> saveLocations(List<NssLocation> locations) {
        return nssLocationRepository.saveAll(locations);
    }
}
