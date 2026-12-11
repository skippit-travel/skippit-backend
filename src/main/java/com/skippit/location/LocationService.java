package com.skippit.location;

import com.skippit.common.AbstractService;
import com.skippit.common.Status;
import com.skippit.product.BookingManagerSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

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

    public Country updateCountry(Country country) {
        if (!countryRepository.existsById(country.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return countryRepository.save(country);
    }

    public Optional<Country> getCountry(Long id) {
        return countryRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<AdminCountryResponse> findAllCountries() {
        return countryRepository.findAll().stream().map(AdminCountryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CountryResponse> findAllActiveCountries(Locale locale) {
        return countryRepository.findAllByStatus(Status.ACTIVE)
                .stream()
                .map(country -> CountryResponse.from(country, locale))
                .toList();
    }

    public boolean hasRegionsForCountry(Long countryId) {
        return regionRepository.existsByCountryId(countryId);
    }

    public void hardDeleteCountry(Long id) {
        countryRepository.deleteById(id);
    }

    public AdminRegionResponse createRegion(AdminRegionDto dto) {
        var country = getCountry(dto.country().id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
        var region = TransformLocation.fromDto(null, dto);
        region.setCountry(country);
        return AdminRegionResponse.from(regionRepository.save(region));
    }

    public AdminRegionResponse updateRegion(Long regionId, AdminRegionDto dto) {
        if (!regionRepository.existsById(regionId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return AdminRegionResponse.from(regionRepository.save(TransformLocation.fromDto(regionId, dto)));
    }

    public Optional<Region> getRegion(Long id) {
        return regionRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<AdminRegionResponse> findAllRegions() {
        return regionRepository.findAll().stream().map(AdminRegionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<RegionResponse> findAllActiveRegions(Locale locale) {
        return regionRepository.findAllByStatus(Status.ACTIVE)
                .stream()
                .map(region -> RegionResponse.from(region, locale))
                .toList();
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

    @Transactional(readOnly = true)
    public List<AdminLocationResponse> findAllLocations() {
        return repo.findAll().stream().map(AdminLocationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> findAllActiveLocations(Locale locale) {
        return repo.findAllByStatus(Status.ACTIVE)
                .stream()
                .map(location -> LocationResponse.from(location, locale))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LocationTeaserResponse> findAllActiveLocationTeasers(Locale locale) {
        return repo.findAllByStatus(Status.ACTIVE)
                .stream()
                .map(location -> LocationTeaserResponse.from(location, locale))
                .toList();
    }

    public Optional<LocationMapping> getMapping(BookingManagerSource source, Long externalLocationId) {
        return locationMappingRepository.findBySourceAndLocationId(source, externalLocationId);
    }

    public LocationMapping saveMapping(LocationMapping mapping) {
        return locationMappingRepository.save(mapping);
    }

    public void deleteMappings(Long locationId) {
        locationMappingRepository.deleteByLocationId(locationId);
    }

    public AdminLocationResponse createLocation(AdminLocationDto dto) {
        var region = getRegion(dto.region().id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));

        var location = TransformLocation.fromDto(null, dto);
        location.setRegion(region);
        location = save(location);

        if (dto.nausysLocationMapping() != null) {
            var mapping = TransformLocation.newLocationMapping(
                    location,
                    dto.nausysLocationMapping().externalLocationId(),
                    dto.nausysLocationMapping().source()
            );
            location.setNausysMapping(saveMapping(mapping));
        }
        return AdminLocationResponse.from(location);
    }

    public AdminLocationResponse updateLocation(Long locationId, AdminLocationDto dto) {
        if (!repo.existsById(locationId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        var location = save(TransformLocation.fromDto(locationId, dto));

        var mappingDto = dto.nausysLocationMapping();
        if (mappingDto != null) {
            var storedMapping = getMapping(mappingDto.source(), locationId);
            var mapping = storedMapping
                    .filter(m -> m.getExternalLocationId().equals(mappingDto.externalLocationId()))
                    .orElseGet(() -> {
                        // externalLocationId is part of the primary key, which Hibernate cannot update
                        storedMapping.ifPresent(locationMappingRepository::delete);
                        return saveMapping(TransformLocation.newLocationMapping(location, mappingDto.externalLocationId(), mappingDto.source()));
                    });
            location.setNausysMapping(mapping);
        }
        return AdminLocationResponse.from(location);
    }

    public void deleteLocation(Long locationId) {
        deleteMappings(locationId);
        hardDelete(locationId);
    }
}
