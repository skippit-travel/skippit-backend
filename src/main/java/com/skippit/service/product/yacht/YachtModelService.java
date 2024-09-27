package com.skippit.service.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.yacht.YachtModel;
import com.skippit.model.product.yacht.YachtModelMapping;
import com.skippit.repository.product.yacht.YachtModelMappingRepository;
import com.skippit.repository.product.yacht.YachtModelRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
public class YachtModelService extends AbstractService<YachtModel, YachtModelRepository> {
    private final YachtModelMappingRepository yachtModelMappingRepository;

    /**
     * Constructor
     *
     * @param yachtModelRepository YachtModelRepository
     * @param yachtModelMappingRepository YachtModelMappingRepository
     */
    @Autowired
    public YachtModelService(YachtModelRepository yachtModelRepository, YachtModelMappingRepository yachtModelMappingRepository) {
        super(yachtModelRepository);
        this.yachtModelMappingRepository = yachtModelMappingRepository;
    }

    /**
     * Retrieves a mapping of external sail type IDs to SailType objects based on the specified source.
     *
     * @param source BookingManagerSource - The source from which to retrieve sail type mappings.
     * @return Map<Long, SailType>
     */
    public Map<Long, YachtModel> getMappings(BookingManagerSource source) {
        return yachtModelMappingRepository.findAllBySource(source)
                .stream()
                .collect(Collectors.toMap(YachtModelMapping::getExternalModelId, YachtModelMapping::getModel));
    }
}
