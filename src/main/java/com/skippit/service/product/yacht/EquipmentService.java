package com.skippit.service.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import com.skippit.model.product.yacht.Equipment;
import com.skippit.model.product.yacht.EquipmentMapping;
import com.skippit.repository.product.yacht.EquipmentMappingRepository;
import com.skippit.repository.product.yacht.EquipmentRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EquipmentService extends AbstractService<Equipment, EquipmentRepository> {
    private final EquipmentMappingRepository equipmentMappingRepository;

    /**
     * Constructor
     *
     * @param equipmentRepository EquipmentRepository
     * @param equipmentMappingRepository EquipmentMappingRepository
     */
    @Autowired
    public EquipmentService(EquipmentRepository equipmentRepository, EquipmentMappingRepository equipmentMappingRepository) {
        super(equipmentRepository);
        this.equipmentMappingRepository = equipmentMappingRepository;
    }

    /**
     * Retrieves a mapping of external sail type IDs to Equipment objects based on the specified source.
     *
     * @param source BookingManagerSource - The source from which to retrieve sail type mappings.
     * @return Map<Long, Equipment>
     */
    public Map<Long, Equipment> getMappings(BookingManagerSource source) {
        return equipmentMappingRepository.findAllBySource(source)
                .stream()
                .collect(Collectors.toMap(EquipmentMapping::getExternalEquipmentId, EquipmentMapping::getEquipment));
    }
}
