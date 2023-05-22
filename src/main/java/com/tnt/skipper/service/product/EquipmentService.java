package com.tnt.skipper.service.product;

import com.tnt.skipper.model.product.Equipment;
import com.tnt.skipper.model.product.EquipmentCategory;
import com.tnt.skipper.repository.product.EquipmentCategoryRepository;
import com.tnt.skipper.repository.product.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Consumer;

@Service(EquipmentService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class EquipmentService {
    public static final String SPRING_KEY = "com.tnt.skipper.service.product.EquipmentService";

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

        Consumer<Equipment> fetchCategoryReference = eq -> {
            if (eq.getEquipmentCategory().getId() != null) {
                eq.setEquipmentCategory(equipmentCategoryRepository.getReferenceById(eq.getEquipmentCategory().getId()));
            }
            else {
                eq.setEquipmentCategory(null);
            }
        };

        return equipmentRepository.saveAll(
            equipment.stream()
                .peek(fetchCategoryReference)
                .toList()
        );
    }

    public List<EquipmentCategory> saveCategories(List<EquipmentCategory> categories) {
        return equipmentCategoryRepository.saveAll(categories);
    }
}
