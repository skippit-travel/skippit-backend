package com.skippit.service.location;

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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@Service(LocationService.SPRING_KEY)
public class LocationService extends AbstractService<Location, LocationRepository> {
	public static final String SPRING_KEY = "com.skippit.service.location.LocationService";

    private final RegionRepository regionRepository;
    private final CountryRepository countryRepository;
    private final LocationMappingRepository locationMappingRepository;

	/**
	 * Constructor
	 *
     * @param repo LocationRepository
     * @param regionRepository RegionRepository
     * @param countryRepository CountryRepository
     * @param locationMappingRepository LocationMappingRepository
     */
	@Autowired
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

    /**
     * Saves the given Country entity to the database.
     *
     * @param country Country - The Country entity to be saved.
     * @return Country
     */
    public Country saveCountry(Country country) {
        return countryRepository.save(country);
    }

    /**
     * Retrieves a Country entity by its ID.
     *
     * @param id Long - The ID of the Country to be retrieved.
     * @return Optional<Country>
     */
    public Optional<Country> getCountry(Long id) {
        return countryRepository.findById(id);
    }

    /**
     * Retrieves a paginated list of all countries.
     *
     * @param pageable Pageable - The pageable object specifying the pagination configuration.
     * @return Page<Country>
     */
    public Page<Country> findAllCountries(Pageable pageable) {
        return countryRepository.findAll(pageable);
    }

    /**
     * Checks if there are any regions associated with the specified country.
     *
     * @param countryId Long
     * @return true
     */
    public boolean hasRegionsForCountry(Long countryId) {
        return regionRepository.existsByCountryId(countryId);
    }

    /**
     * Permanently deletes a country entry from the database given its unique identifier.
     *
     * @param id Long
     */
    public void hardDeleteCountry(Long id) {
        countryRepository.deleteById(id);
    }

    /**
     * Saves the given Region entity to the database.
     *
     * @param region Region - The Region entity to be saved.
     * @return Region
     */
    public Region saveRegion(Region region) {
        return regionRepository.save(region);
    }

    /**
     * Retrieves a Region entity by its ID.
     *
     * @param id Long - The ID of the Region to be retrieved.
     * @return Optional<Region>
     */
    public Optional<Region> getRegion(Long id) {
        return regionRepository.findById(id);
    }

    /**
     * Retrieves a paginated list of all regions.
     *
     * @param pageable Pageable - The pageable object specifying the pagination configuration.
     * @return Page<Region>
     */
    public Page<Region> findAllRegions(Pageable pageable) {
        return regionRepository.findAll(pageable);
    }

    /**
     * Retrieves a list of all regions that are currently active.
     *
     * @return List<Region>
     */
    public List<Region> findAllActiveRegions() {
        return regionRepository.findAllByStatus(Status.ACTIVE);
    }

    /**
     * Checks if there are locations available for the specified region.
     *
     * @param regionId Long
     * @return true
     */
    public boolean hasLocationsForRegion(Long regionId) {
        return getRepo().existsByRegionId(regionId);
    }

    /**
     * Permanently deletes a region identified by its unique ID from the repository.
     *
     * @param id Long
     */
    public void hardDeleteRegion(Long id) {
        regionRepository.deleteById(id);
    }

    /**
     * Finds a location by its unique code.
     *
     * @param code the unique identifier code of the location to be retrieved
     * @return Optional<Location>
     */
    public Optional<Location> findLocationByCode(String code) {
        return getRepo().findOneByCode(code);
    }

    /**
     * Retrieves a list of all active locations from the repository.
     *
     * @return List<Location>
     */
    public List<Location> findAllActiveLocations() {
        return getRepo().findAllByStatus(Status.ACTIVE);
    }

    /**
     * Retrieves a LocationMapping entity based on the specified booking manager source
     * and the external location ID.
     *
     * @param source BookingManagerSource
     * @param externalLocationId Long
     * @return LocationMapping
     */
    public Optional<LocationMapping> getMapping(BookingManagerSource source, Long externalLocationId) {
        return locationMappingRepository.findBySourceAndLocationId(source, externalLocationId);
    }

    /**
     * Saves the given LocationMapping entity to the database.
     *
     * @param mapping LocationMapping - The LocationMapping entity to be saved.
     * @return LocationMapping
     */
    public LocationMapping saveMapping(LocationMapping mapping) {
        return locationMappingRepository.save(mapping);
    }

    /**
     * Retrieves a mapping of external location IDs to Location objects based on the specified source.
     *
     * @param source BookingManagerSource - The source from which to retrieve steering type mappings.
     * @return Map<Long, Location>
     */
    public Map<Long, Location> getMappings(BookingManagerSource source) {
        return locationMappingRepository.findAllBySource(source)
                .stream()
                .collect(Collectors.toMap(LocationMapping::getExternalLocationId, LocationMapping::getLocation));
    }

    /**
     * Deletes all mappings associated with the specified location ID.
     *
     * @param locationId Long - ID of the location whose mappings are to be deleted.
     */
    public void deleteMappings(Long locationId) {
        locationMappingRepository.deleteByLocationId(locationId);
    }
}
