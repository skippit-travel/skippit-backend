package com.skippit.service.location;

import com.skippit.model.location.Location;
import com.skippit.model.location.LocationMapping;
import com.skippit.model.product.BookingManagerSource;
import com.skippit.repository.location.LocationMappingRepository;
import com.skippit.repository.location.LocationRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

/**
 *
 * @author TnT
 *
 */
@Service(LocationService.SPRING_KEY)
public class LocationService extends AbstractService<Location, LocationRepository> {
	public static final String SPRING_KEY = "com.skippit.service.location.LocationService";

    private final LocationMappingRepository locationMappingRepository;

	/**
	 * Constructor
	 *
     * @param repo LocationRepository
	 * @param locationMappingRepository LocationMappingRepository
	 */
	@Autowired
	public LocationService(LocationRepository repo, LocationMappingRepository locationMappingRepository) {
		super(repo);
        this.locationMappingRepository = locationMappingRepository;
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
}
