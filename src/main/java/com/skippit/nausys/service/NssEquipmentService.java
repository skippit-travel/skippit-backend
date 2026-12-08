package com.skippit.nausys.service;

import com.skippit.nausys.model.NssEquipment;
import com.skippit.nausys.model.NssEquipmentCategory;
import com.skippit.nausys.repository.NssEquipmentCategoryRepository;
import com.skippit.nausys.repository.NssEquipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.UnaryOperator;

@Service
@Transactional(propagation= Propagation.REQUIRED)
public class NssEquipmentService {
    private final NssEquipmentRepository nssEquipmentRepository;
    private final NssEquipmentCategoryRepository nssEquipmentCategoryRepository;

    protected NssEquipmentService(NssEquipmentRepository nssEquipmentRepository, NssEquipmentCategoryRepository nssEquipmentCategoryRepository) {
        this.nssEquipmentRepository = nssEquipmentRepository;
        this.nssEquipmentCategoryRepository = nssEquipmentCategoryRepository;
    }

    public List<NssEquipment> saveEquipment(List<NssEquipment> equipment) {
        UnaryOperator<NssEquipment> fetchCategoryReference = eq -> eq.toBuilder()
                .equipmentCategory(eq.getEquipmentCategory().getId() != null
                        ? nssEquipmentCategoryRepository.getReferenceById(eq.getEquipmentCategory().getId())
                        : null
                ).build();

        return nssEquipmentRepository.saveAll(
            equipment.stream()
                .map(fetchCategoryReference)
                .toList()
        );
    }

    public List<NssEquipmentCategory> saveCategories(List<NssEquipmentCategory> categories) {
        return nssEquipmentCategoryRepository.saveAll(categories);
    }
}
