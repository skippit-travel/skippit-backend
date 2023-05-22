package com.tnt.skipper.service.product;

import com.tnt.skipper.model.product.Yacht;
import com.tnt.skipper.model.product.YachtEquipmentAssoc;
import com.tnt.skipper.repository.product.*;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Consumer;

@Service(YachtService.SPRING_KEY)
public class YachtService extends AbstractService<Yacht, YachtRepository>  {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.YachtService";

    private final SailTypeRepository sailTypeRepository;
    private final SteeringTypeRepository steeringTypeRepository;
    private final LocationRepository locationRepository;
    private final EquipmentRepository equipmentRepository;
    private final YachtModelRepository yachtModelRepository;
    private final YachtEquipmentAssocRepository yachtEquipmentAssocRepository;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     * @param sailTypeRepository SailTypeRepository
     * @param steeringTypeRepository SteeringTypeRepository
     * @param locationRepository LocationRepository
     * @param equipmentRepository EquipmentRepository
     * @param yachtModelRepository YachtModelRepository
     * @param yachtEquipmentAssocRepository YachtEquipmentAssocRepository
     */
    @Autowired
    protected YachtService(
            YachtRepository repo,
            SailTypeRepository sailTypeRepository,
            SteeringTypeRepository steeringTypeRepository,
            LocationRepository locationRepository,
            EquipmentRepository equipmentRepository,
            YachtModelRepository yachtModelRepository,
            YachtEquipmentAssocRepository yachtEquipmentAssocRepository
    ) {
        super(repo);
        this.sailTypeRepository = sailTypeRepository;
        this.steeringTypeRepository = steeringTypeRepository;
        this.locationRepository = locationRepository;
        this.equipmentRepository = equipmentRepository;
        this.yachtModelRepository = yachtModelRepository;
        this.yachtEquipmentAssocRepository = yachtEquipmentAssocRepository;
    }

    public List<Yacht> saveYachts(List<Yacht> yachts) {

        Consumer<Yacht> fetchSailTypeReference = yacht -> yacht.setSailType(
                yacht.getSailType().getId() != null
                        ? sailTypeRepository.getReferenceById(yacht.getSailType().getId())
                        : null
        );

        Consumer<Yacht> fetchSteeringTypeReference = yacht -> yacht.setSteeringType(
                yacht.getSteeringType().getId() != null
                        ? steeringTypeRepository.getReferenceById(yacht.getSteeringType().getId())
                        : null
        );

        return getRepo().saveAll(
            yachts.stream()
                .peek(fetchSailTypeReference)
                .peek(fetchSteeringTypeReference)
                .peek(yacht -> {
                    yacht.setLocation(locationRepository.getReferenceById(yacht.getLocation().getId()));
                    yacht.setModel(yachtModelRepository.getReferenceById(yacht.getModel().getId()));
                })
                .toList()
        );
    }

    public List<YachtEquipmentAssoc> saveEquipment(List<YachtEquipmentAssoc> equipmentAssocs) {
        return yachtEquipmentAssocRepository.saveAll(
            equipmentAssocs.stream()
                .peek(assoc -> {
                    assoc.setYacht(getRepo().getReferenceById(assoc.getYacht().getId()));
                    assoc.setEquipment(equipmentRepository.getReferenceById(assoc.getEquipment().getId()));
                })
                .toList()
        );
    }
}
