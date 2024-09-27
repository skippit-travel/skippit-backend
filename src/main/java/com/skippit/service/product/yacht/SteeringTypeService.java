package com.skippit.service.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.yacht.SteeringType;
import com.skippit.model.product.yacht.SteeringTypeMapping;
import com.skippit.repository.product.yacht.SteeringTypeMappingRepository;
import com.skippit.repository.product.yacht.SteeringTypeRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SteeringTypeService extends AbstractService<SteeringType, SteeringTypeRepository> {
    private final SteeringTypeMappingRepository steeringTypeMappingRepository;

    /**
     * Constructor
     *
     * @param steeringTypeRepository SteeringTypeRepository
     * @param steeringTypeMappingRepository SteeringTypeMappingRepository
     */
    @Autowired
    public SteeringTypeService(SteeringTypeRepository steeringTypeRepository, SteeringTypeMappingRepository steeringTypeMappingRepository) {
        super(steeringTypeRepository);
        this.steeringTypeMappingRepository = steeringTypeMappingRepository;
    }

    /**
     * Retrieves a mapping of external steering type IDs to SteeringType objects based on the specified source.
     *
     * @param source BookingManagerSource - The source from which to retrieve steering type mappings.
     * @return Map<Long, SteeringType>
     */
    public Map<Long, SteeringType> getMappings(BookingManagerSource source) {
        return steeringTypeMappingRepository.findAllBySource(source)
                .stream()
                .collect(Collectors.toMap(SteeringTypeMapping::getExternalSteeringTypeId, SteeringTypeMapping::getSteeringType));
    }
}
