package com.skippit.service.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.yacht.SteeringType;
import com.skippit.model.product.yacht.SteeringTypeMapping;
import com.skippit.repository.product.yacht.SteeringTypeMappingRepository;
import com.skippit.repository.product.yacht.SteeringTypeRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SteeringTypeService extends AbstractService<SteeringType, SteeringTypeRepository> {
    private final SteeringTypeMappingRepository steeringTypeMappingRepository;

    public SteeringTypeService(SteeringTypeRepository steeringTypeRepository, SteeringTypeMappingRepository steeringTypeMappingRepository) {
        super(steeringTypeRepository);
        this.steeringTypeMappingRepository = steeringTypeMappingRepository;
    }

    public Map<Long, SteeringType> getMappings(BookingManagerSource source) {
        return steeringTypeMappingRepository.findAllBySource(source)
                .stream()
                .collect(Collectors.toMap(SteeringTypeMapping::getExternalSteeringTypeId, SteeringTypeMapping::getSteeringType));
    }
}
