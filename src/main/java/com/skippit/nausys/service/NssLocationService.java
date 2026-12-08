package com.skippit.nausys.service;

import com.skippit.nausys.model.NssCountry;
import com.skippit.nausys.model.NssLocation;
import com.skippit.nausys.model.NssRegion;
import com.skippit.nausys.repository.NssCountryRepository;
import com.skippit.nausys.repository.NssLocationRepository;
import com.skippit.nausys.repository.NssRegionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.UnaryOperator;

@Service
@Transactional(propagation= Propagation.REQUIRED)
public class NssLocationService {
    private final NssRegionRepository nssRegionRepository;
    private final NssCountryRepository nssCountryRepository;
    private final NssLocationRepository nssLocationRepository;

    public NssLocationService(
            NssRegionRepository nssRegionRepository,
            NssCountryRepository nssCountryRepository,
            NssLocationRepository nssLocationRepository
    ) {
        this.nssRegionRepository = nssRegionRepository;
        this.nssCountryRepository = nssCountryRepository;
        this.nssLocationRepository = nssLocationRepository;
    }

    public List<NssLocation> getAll() {
        return nssLocationRepository.findAll();
    }

    public List<NssCountry> saveCountries(List<NssCountry> countries) {
        return nssCountryRepository.saveAll(countries);
    }

    public List<NssRegion> saveRegions(List<NssRegion> regions) {
        UnaryOperator<NssRegion> fetchReferences = region -> region.toBuilder()
                .country(nssCountryRepository.getReferenceById(region.getCountry().getId()))
                .build();

        return nssRegionRepository.saveAll(
            regions.stream()
                .map(fetchReferences)
                .toList()
        );
    }

    public List<NssLocation> saveLocations(List<NssLocation> locations) {
        UnaryOperator<NssLocation> fetchReferences = location -> location.toBuilder()
                .region(nssRegionRepository.getReferenceById(location.getRegion().getId()))
                .build();

        return nssLocationRepository.saveAll(
            locations.stream()
                .map(fetchReferences)
                .toList()
        );
    }
}
