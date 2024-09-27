package com.skippit.service.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.yacht.SailType;
import com.skippit.model.product.yacht.SailTypeMapping;
import com.skippit.repository.product.yacht.SailTypeMappingRepository;
import com.skippit.repository.product.yacht.SailTypeRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SailTypeService extends AbstractService<SailType, SailTypeRepository> {
    private final SailTypeMappingRepository sailTypeMappingRepository;

    /**
     * Constructor
     *
     * @param sailTypeRepository SailTypeRepository
     * @param sailTypeMappingRepository SailTypeMappingRepository
     */
    @Autowired
    public SailTypeService(SailTypeRepository sailTypeRepository, SailTypeMappingRepository sailTypeMappingRepository) {
        super(sailTypeRepository);
        this.sailTypeMappingRepository = sailTypeMappingRepository;
    }

    /**
     * Retrieves a mapping of external sail type IDs to SailType objects based on the specified source.
     *
     * @param source BookingManagerSource - The source from which to retrieve sail type mappings.
     * @return Map<Long, SailType>
     */
    public Map<Long, SailType> getMappings(BookingManagerSource source) {
        return sailTypeMappingRepository.findAllBySource(source)
                .stream()
                .collect(Collectors.toMap(SailTypeMapping::getExternalSailTypeId, SailTypeMapping::getSailType));
    }
}
