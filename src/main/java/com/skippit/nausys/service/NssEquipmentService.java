package com.skippit.nausys.service;

import com.skippit.nausys.model.NssEquipment;
import com.skippit.nausys.model.NssEquipmentCategory;
import com.skippit.nausys.repository.NssEquipmentCategoryRepository;
import com.skippit.nausys.repository.NssEquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.UnaryOperator;

@Service(NssEquipmentService.SPRING_KEY)
@Transactional(propagation= Propagation.REQUIRED)
public class NssEquipmentService {
    public static final String SPRING_KEY = "com.skippit.nausys.service.NssEquipmentService";

    private final NssEquipmentRepository nssEquipmentRepository;
    private final NssEquipmentCategoryRepository nssEquipmentCategoryRepository;

    /**
     * Constructor
     *
     * @param nssEquipmentRepository EquipmentRepository
     * @param nssEquipmentCategoryRepository EquipmentCategoryRepository
     */
    @Autowired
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
