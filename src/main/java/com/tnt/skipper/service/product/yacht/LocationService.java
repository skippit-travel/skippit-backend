package com.tnt.skipper.service.product.yacht;

import com.tnt.skipper.model.product.yacht.Country;
import com.tnt.skipper.model.product.yacht.Location;
import com.tnt.skipper.model.product.yacht.Region;
import com.tnt.skipper.repository.product.yacht.CountryRepository;
import com.tnt.skipper.repository.product.yacht.LocationRepository;
import com.tnt.skipper.repository.product.yacht.RegionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.UnaryOperator;

@Service(LocationService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class LocationService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.yacht.LocationService";

    private final RegionRepository regionRepository;
    private final CountryRepository countryRepository;
    private final LocationRepository locationRepository;

    public LocationService(
            RegionRepository regionRepository,
            CountryRepository countryRepository,
            LocationRepository locationRepository
    ) {
        this.regionRepository = regionRepository;
        this.countryRepository = countryRepository;
        this.locationRepository = locationRepository;
    }

    public List<Country> saveCountries(List<Country> countries) {
        return countryRepository.saveAll(countries);
    }

    public List<Region> saveRegions(List<Region> regions) {

        UnaryOperator<Region> fetchReferences = region -> region.toBuilder()
                .country(countryRepository.getReferenceById(region.getCountry().getId()))
                .build();

        return regionRepository.saveAll(
            regions.stream()
                .map(fetchReferences)
                .toList()
        );
    }

    public List<Location> saveLocations(List<Location> locations) {

        UnaryOperator<Location> fetchReferences = location -> location.toBuilder()
                .region(regionRepository.getReferenceById(location.getRegion().getId()))
                .build();

        return locationRepository.saveAll(
            locations.stream()
                .map(fetchReferences)
                .toList()
        );
    }
}
