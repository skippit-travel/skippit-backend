package com.skippit.service.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.yacht.SailType;
import com.skippit.model.product.yacht.SailTypeMapping;
import com.skippit.repository.product.yacht.SailTypeMappingRepository;
import com.skippit.repository.product.yacht.SailTypeRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SailTypeService extends AbstractService<SailType, SailTypeRepository> {
    private final SailTypeMappingRepository sailTypeMappingRepository;

    public SailTypeService(SailTypeRepository sailTypeRepository, SailTypeMappingRepository sailTypeMappingRepository) {
        super(sailTypeRepository);
        this.sailTypeMappingRepository = sailTypeMappingRepository;
    }

    public Map<Long, SailType> getMappings(BookingManagerSource source) {
        return sailTypeMappingRepository.findAllBySource(source)
                .stream()
                .collect(Collectors.toMap(SailTypeMapping::getExternalSailTypeId, SailTypeMapping::getSailType));
    }
}
