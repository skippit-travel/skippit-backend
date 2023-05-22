package com.tnt.skipper.service.product;

import com.tnt.skipper.model.product.Country;
import com.tnt.skipper.model.product.Location;
import com.tnt.skipper.model.product.Region;
import com.tnt.skipper.repository.product.CountryRepository;
import com.tnt.skipper.repository.product.LocationRepository;
import com.tnt.skipper.repository.product.RegionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service(LocationService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class LocationService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.LocationService";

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
        return regionRepository.saveAll(
            regions.stream()
                .peek(region -> region.setCountry(countryRepository.getReferenceById(region.getCountry().getId())))
                .toList()
        );
    }

    public List<Location> saveLocations(List<Location> locations) {
        return locationRepository.saveAll(
            locations.stream()
                .peek(location -> location.setRegion(regionRepository.getReferenceById(location.getRegion().getId())))
                .toList()
        );
    }
}
