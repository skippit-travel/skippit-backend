package com.skippit.nausys.service;

import com.skippit.nausys.model.NssCountry;
import com.skippit.nausys.model.NssLocation;
import com.skippit.nausys.model.NssRegion;
import com.skippit.nausys.repository.NssCountryRepository;
import com.skippit.nausys.repository.NssLocationRepository;
import com.skippit.nausys.repository.NssRegionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.UnaryOperator;

@Service(NssLocationService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class NssLocationService {
    public static final String SPRING_KEY = "com.skippit.nausys.service.NssLocationService";

    private final NssRegionRepository nssRegionRepository;
    private final NssCountryRepository nssCountryRepository;
    private final NssLocationRepository nssLocationRepository;

    /**
     * Constructor
     *
     * @param nssRegionRepository NssRegionRepository
     * @param nssCountryRepository NssCountryRepository
     * @param nssLocationRepository NssLocationRepository
     */
    @Autowired
    public NssLocationService(
            NssRegionRepository nssRegionRepository,
            NssCountryRepository nssCountryRepository,
            NssLocationRepository nssLocationRepository
    ) {
        this.nssRegionRepository = nssRegionRepository;
        this.nssCountryRepository = nssCountryRepository;
        this.nssLocationRepository = nssLocationRepository;
    }

    /**
     * Retrieves all NssLocation entities from the repository.
     *
     * @return List<NssLocation>
     */
    public List<NssLocation> getAll() {
        return nssLocationRepository.findAll();
    }

    /**
     * Save countries
     *
     * @param countries List<NssCountry>
     * @return List<NssCountry>
     */
    public List<NssCountry> saveCountries(List<NssCountry> countries) {
        return nssCountryRepository.saveAll(countries);
    }

    /**
     * Save regions
     *
     * @param regions List<NssRegion>
     * @return List<NssRegion>
     */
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

    /**
     * Save locations
     *
     * @param locations List<NssLocation>
     * @return List<NssLocation>
     */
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
