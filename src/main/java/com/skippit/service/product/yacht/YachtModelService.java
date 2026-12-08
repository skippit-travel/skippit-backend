package com.skippit.service.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.yacht.YachtModel;
import com.skippit.model.product.yacht.YachtModelMapping;
import com.skippit.repository.product.yacht.YachtModelMappingRepository;
import com.skippit.repository.product.yacht.YachtModelRepository;
import com.skippit.service.AbstractService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
public class YachtModelService extends AbstractService<YachtModel, YachtModelRepository> {
    private final YachtModelMappingRepository yachtModelMappingRepository;

    public YachtModelService(YachtModelRepository yachtModelRepository, YachtModelMappingRepository yachtModelMappingRepository) {
        super(yachtModelRepository);
        this.yachtModelMappingRepository = yachtModelMappingRepository;
    }

    public Map<Long, YachtModel> getMappings(BookingManagerSource source) {
        return yachtModelMappingRepository.findAllBySource(source)
                .stream()
                .collect(Collectors.toMap(YachtModelMapping::getExternalModelId, YachtModelMapping::getModel));
    }
}
