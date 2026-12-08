package com.skippit.nausys;

import com.skippit.model.base.BaseModel;
import com.skippit.model.base.Status;
import com.skippit.model.product.yacht.*;
import com.skippit.nausys.NausysMappings.Mapping;
import com.skippit.nausys.dto.*;
import com.skippit.nausys.service.NssLocationService;
import com.skippit.nausys.util.transform.TransformTranslation;
import com.skippit.nausys.util.transform.clone.TransformNssLocation;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
@Transactional
public class CatalogueSyncService {
    @PersistenceContext
    private EntityManager entityManager;

    private final NausysMappings mappings;
    private final NssLocationService nssLocationService;

    public CatalogueSyncService(NausysMappings mappings, NssLocationService nssLocationService) {
        this.mappings = mappings;
        this.nssLocationService = nssLocationService;
    }

    public void syncLocations(List<NAUSYS_RestLocation> locations) {
        nssLocationService.saveLocations(locations.stream().map(TransformNssLocation::fromNausys).toList());
    }

    public void syncSailTypes(List<NAUSYS_RestSailType> sailTypes) {
        upsert(NausysMappings.SAIL_TYPE, sailTypes, NAUSYS_RestSailType::getId, SailType::new,
                (sailType, dto) -> sailType.setName(TransformTranslation.fromNausys(dto.getName())));
    }

    public void syncSteeringTypes(List<NAUSYS_RestSteeringType> steeringTypes) {
        upsert(NausysMappings.STEERING_TYPE, steeringTypes, NAUSYS_RestSteeringType::getId, SteeringType::new,
                (steeringType, dto) -> steeringType.setName(TransformTranslation.fromNausys(dto.getName())));
    }

    public void syncYachtCategories(List<NAUSYS_RestYachtCategory> categories) {
        upsert(NausysMappings.YACHT_CATEGORY, categories, NAUSYS_RestYachtCategory::getId, YachtCategory::new,
                (category, dto) -> category.setName(TransformTranslation.fromNausys(dto.getName())));
    }

    public void syncYachtBuilders(List<NAUSYS_RestYachtBuilder> builders) {
        upsert(NausysMappings.YACHT_BUILDER, builders, NAUSYS_RestYachtBuilder::getId, YachtBuilder::new,
                (builder, dto) -> builder.setName(dto.getName()));
    }

    public void syncYachtModels(List<NAUSYS_RestYachtModel> models) {
        Map<Long, YachtCategory> categories = mappings.find(NausysMappings.YACHT_CATEGORY);
        Map<Long, YachtBuilder> builders = mappings.find(NausysMappings.YACHT_BUILDER);
        upsert(NausysMappings.YACHT_MODEL, models, NAUSYS_RestYachtModel::getId, YachtModel::new, (model, dto) -> {
            model.setName(dto.getName());
            model.setBeam(dto.getBeam());
            model.setLength(dto.getLoa());
            model.setDraught(dto.getDraft());
            model.setFuelTank(dto.getFuelTank());
            model.setWaterTank(dto.getWaterTank());
            model.setWc(dto.getWc());
            model.setCabins(dto.getCabins());
            model.setDisplacement(dto.getDisplacement());
            model.setCategory(categories.get(dto.getYachtCategoryId()));
            model.setBuilder(builders.get(dto.getYachtBuilderId()));
        });
    }

    public void syncEquipmentCategories(List<NAUSYS_RestEquipmentCategory> categories) {
        upsert(NausysMappings.EQUIPMENT_CATEGORY, categories, NAUSYS_RestEquipmentCategory::getId, EquipmentCategory::new,
                (category, dto) -> category.setName(TransformTranslation.fromNausys(dto.getName())));
    }

    public void syncEquipment(List<NAUSYS_RestEquipment> equipment) {
        Map<Long, EquipmentCategory> categories = mappings.find(NausysMappings.EQUIPMENT_CATEGORY);
        upsert(NausysMappings.EQUIPMENT, equipment, NAUSYS_RestEquipment::getId, Equipment::new, (item, dto) -> {
            item.setName(TransformTranslation.fromNausys(dto.getName()));
            item.setEquipmentCategory(categories.get(dto.getCategoryId()));
        });
    }

    private <D, E extends BaseModel> void upsert(
            Mapping<E> mapping,
            List<D> items,
            Function<D, Long> externalId,
            Supplier<E> create,
            BiConsumer<E, D> copy
    ) {
        Map<Long, E> existing = mappings.find(mapping);
        Map<Long, E> created = new HashMap<>();
        for (D item : items) {
            Long id = externalId.apply(item);
            E entity = existing.containsKey(id) ? existing.get(id) : created.computeIfAbsent(id, newId -> create.get());
            copy.accept(entity, item);
        }
        created.values().forEach(entity -> {
            entity.setStatus(Status.ACTIVE);
            entityManager.persist(entity);
        });
        entityManager.flush();
        mappings.save(mapping, created.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().getId())));
    }
}
