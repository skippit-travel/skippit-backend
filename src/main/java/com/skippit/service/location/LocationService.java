package com.skippit.service.location;

import com.skippit.dto.location.AdminCountryResponse;
import com.skippit.dto.location.AdminLocationDto;
import com.skippit.dto.location.AdminLocationResponse;
import com.skippit.dto.location.AdminRegionDto;
import com.skippit.dto.location.AdminRegionResponse;
import com.skippit.dto.location.CountryResponse;
import com.skippit.dto.location.LocationResponse;
import com.skippit.dto.location.LocationTeaserResponse;
import com.skippit.dto.location.RegionResponse;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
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

    @Transactional(readOnly = true)
    public Page<AdminCountryResponse> findAllCountries(Pageable pageable) {
        return countryRepository.findAll(pageable).map(AdminCountryResponse::from);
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
        var country = getCountry(dto.getCountry().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
        var region = TransformLocation.fromDto(dto);
        region.setCountry(country);
        return AdminRegionResponse.from(regionRepository.save(region));
    }

    public AdminRegionResponse updateRegion(AdminRegionDto dto) {
        return AdminRegionResponse.from(regionRepository.save(TransformLocation.fromDto(dto)));
    }

    public Optional<Region> getRegion(Long id) {
        return regionRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Page<AdminRegionResponse> findAllRegions(Pageable pageable) {
        return regionRepository.findAll(pageable).map(AdminRegionResponse::from);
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
    public Page<AdminLocationResponse> findAllLocations(Pageable pageable) {
        return repo.findAll(pageable).map(AdminLocationResponse::from);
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

    public Map<Long, Location> getMappings(BookingManagerSource source) {
        return locationMappingRepository.findAllBySource(source)
                .stream()
                .collect(Collectors.toMap(LocationMapping::getExternalLocationId, LocationMapping::getLocation));
    }

    public void deleteMappings(Long locationId) {
        locationMappingRepository.deleteByLocationId(locationId);
    }

    public AdminLocationResponse createLocation(AdminLocationDto dto) {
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
        return AdminLocationResponse.from(location);
    }

    public AdminLocationResponse updateLocation(Long locationId, AdminLocationDto dto) {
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
        return AdminLocationResponse.from(location);
    }

    public void deleteLocation(Long locationId) {
        deleteMappings(locationId);
        hardDelete(locationId);
    }
}
