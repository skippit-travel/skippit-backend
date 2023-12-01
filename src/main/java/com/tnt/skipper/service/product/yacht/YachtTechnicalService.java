package com.tnt.skipper.service.product.yacht;

import com.tnt.skipper.model.product.yacht.SailType;
import com.tnt.skipper.model.product.yacht.SteeringType;
import com.tnt.skipper.repository.product.yacht.SailTypeRepository;
import com.tnt.skipper.repository.product.yacht.SteeringTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service(YachtTechnicalService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class YachtTechnicalService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.yacht.YachtTechnicalService";

    private final SailTypeRepository sailTypeRepository;
    private final SteeringTypeRepository steeringTypeRepository;

    public YachtTechnicalService(
            SailTypeRepository sailTypeRepository,
            SteeringTypeRepository steeringTypeRepository
    ) {
        this.sailTypeRepository = sailTypeRepository;
        this.steeringTypeRepository = steeringTypeRepository;
    }

    public List<SailType> saveSailTypes(List<SailType> sailTypes) {
        return sailTypeRepository.saveAll(sailTypes);
    }

    public List<SteeringType> saveSteeringTypes(List<SteeringType> steeringTypes) {
        return steeringTypeRepository.saveAll(steeringTypes);
    }
}
