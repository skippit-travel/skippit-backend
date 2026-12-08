package com.skippit.service.location;

import com.skippit.dto.location.AdminLocationDto;
import com.skippit.model.base.Status;
import com.skippit.model.location.Country;
import com.skippit.model.location.Location;
import com.skippit.model.location.LocationMapping;
import com.skippit.model.location.Region;
import com.skippit.model.product.BookingManagerSource;
import com.skippit.repository.location.CountryRepository;
import com.skippit.repository.location.LocationMappingRepository;
import com.skippit.repository.location.LocationRepository;
import com.skippit.repository.location.RegionRepository;
import com.skippit.service.AbstractService;
import com.skippit.transform.location.TransformLocation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LocationService extends AbstractService<Location, LocationRepository> {
    private final RegionRepository regionRepository;
    private final CountryRepository countryRepository;
    private final LocationMappingRepository locationMappingRepository;

    public LocationService(
            LocationRepository repo,
            RegionRepository regionRepository,
            CountryRepository countryRepository,
            LocationMappingRepository locationMappingRepository
    ) {
        super(repo);
        this.regionRepository = regionRepository;
        this.countryRepository = countryRepository;
        this.locationMappingRepository = locationMappingRepository;
    }

    public Country saveCountry(Country country) {
        return countryRepository.save(country);
    }

    public Optional<Country> getCountry(Long id) {
        return countryRepository.findById(id);
    }

    public Page<Country> findAllCountries(Pageable pageable) {
        return countryRepository.findAll(pageable);
    }

    public List<Country> findAllActiveCountries() {
        return countryRepository.findAllByStatus(Status.ACTIVE);
    }

    public boolean hasRegionsForCountry(Long countryId) {
        return regionRepository.existsByCountryId(countryId);
    }

    public void hardDeleteCountry(Long id) {
        countryRepository.deleteById(id);
    }

    public Region saveRegion(Region region) {
        return regionRepository.save(region);
    }

    public Optional<Region> getRegion(Long id) {
        return regionRepository.findById(id);
    }

    public Page<Region> findAllRegions(Pageable pageable) {
        return regionRepository.findAll(pageable);
    }

    public List<Region> findAllActiveRegions() {
        return regionRepository.findAllByStatus(Status.ACTIVE);
    }

    public boolean hasLocationsForRegion(Long regionId) {
        return repo.existsByRegionId(regionId);
    }

    public void hardDeleteRegion(Long id) {
        regionRepository.deleteById(id);
    }

    public Optional<Location> findLocationByCode(String code) {
        return repo.findOneByCode(code);
    }

    public List<Location> findAllActiveLocations() {
        return repo.findAllByStatus(Status.ACTIVE);
    }

    public Optional<LocationMapping> getMapping(BookingManagerSource source, Long externalLocationId) {
        return locationMappingRepository.findBySourceAndLocationId(source, externalLocationId);
    }

    public LocationMapping saveMapping(LocationMapping mapping) {
        return locationMappingRepository.save(mapping);
    }

    public Map<Long, Location> getMappings(BookingManagerSource source) {
        return locationMappingRepository.findAllBySource(source)
                .stream()
                .collect(Collectors.toMap(LocationMapping::getExternalLocationId, LocationMapping::getLocation));
    }

    public void deleteMappings(Long locationId) {
        locationMappingRepository.deleteByLocationId(locationId);
    }

    public Location createLocation(AdminLocationDto dto) {
        var region = getRegion(dto.getRegion().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));

        var location = TransformLocation.fromDto(dto);
        location.setRegion(region);
        location = save(location);

        if (dto.getNausysLocationMapping() != null) {
            var mapping = TransformLocation.newLocationMapping(
                    location,
                    dto.getNausysLocationMapping().externalLocationId(),
                    dto.getNausysLocationMapping().source()
            );
            location.setNausysMapping(saveMapping(mapping));
        }
        return location;
    }

    public Location updateLocation(Long locationId, AdminLocationDto dto) {
        var location = save(TransformLocation.fromDto(dto));

        var mappingDto = dto.getNausysLocationMapping();
        if (mappingDto != null) {
            var mapping = getMapping(mappingDto.source(), locationId)
                    .map(m -> {
                        m.setExternalLocationId(mappingDto.externalLocationId());
                        return m;
                    })
                    .orElseGet(() -> TransformLocation.newLocationMapping(location, mappingDto.externalLocationId(), mappingDto.source()));
            location.setNausysMapping(saveMapping(mapping));
        }
        return location;
    }

    public void deleteLocation(Long locationId) {
        deleteMappings(locationId);
        hardDelete(locationId);
    }
}
