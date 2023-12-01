package com.tnt.skipper.service.product.yacht;

import com.tnt.skipper.model.product.yacht.Equipment;
import com.tnt.skipper.model.product.yacht.EquipmentCategory;
import com.tnt.skipper.repository.product.yacht.EquipmentCategoryRepository;
import com.tnt.skipper.repository.product.yacht.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.UnaryOperator;

@Service(EquipmentService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class EquipmentService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.yacht.EquipmentService";

    private final EquipmentRepository equipmentRepository;
    private final EquipmentCategoryRepository equipmentCategoryRepository;

    /**
     * Constructor
     *
     * @param equipmentRepository EquipmentRepository
     * @param equipmentCategoryRepository EquipmentCategoryRepository
     */
    @Autowired
    protected EquipmentService(EquipmentRepository equipmentRepository, EquipmentCategoryRepository equipmentCategoryRepository) {
        this.equipmentRepository = equipmentRepository;
        this.equipmentCategoryRepository = equipmentCategoryRepository;
    }

    public List<Equipment> saveEquipment(List<Equipment> equipment) {

        UnaryOperator<Equipment> fetchCategoryReference = eq -> eq.toBuilder()
                .equipmentCategory(eq.getEquipmentCategory().getId() != null
                        ? equipmentCategoryRepository.getReferenceById(eq.getEquipmentCategory().getId())
                        : null
                ).build();

        return equipmentRepository.saveAll(
            equipment.stream()
                .map(fetchCategoryReference)
                .toList()
        );
    }

    public List<EquipmentCategory> saveCategories(List<EquipmentCategory> categories) {
        return equipmentCategoryRepository.saveAll(categories);
    }
}
