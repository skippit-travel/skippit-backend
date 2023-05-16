package com.tnt.skipper.service.product;

import com.tnt.skipper.model.product.Yacht;
import com.tnt.skipper.model.product.YachtEquipmentAssoc;
import com.tnt.skipper.repository.product.EquipmentRepository;
import com.tnt.skipper.repository.product.YachtEquipmentAssocRepository;
import com.tnt.skipper.repository.product.YachtRepository;
import com.tnt.skipper.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service(YachtService.SPRING_KEY)
public class YachtService extends AbstractService<Yacht, YachtRepository>  {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.YachtService";

    private final EquipmentRepository equipmentRepository;
    private final YachtEquipmentAssocRepository yachtEquipmentAssocRepository;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     * @param equipmentRepository EquipmentRepository
     * @param yachtEquipmentAssocRepository YachtEquipmentAssocRepository
     */
    @Autowired
    protected YachtService(
            YachtRepository repo,
            EquipmentRepository equipmentRepository,
            YachtEquipmentAssocRepository yachtEquipmentAssocRepository
    ) {
        super(repo);
        this.equipmentRepository = equipmentRepository;
        this.yachtEquipmentAssocRepository = yachtEquipmentAssocRepository;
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
