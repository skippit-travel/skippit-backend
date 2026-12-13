package com.skippit.nausys;

import com.skippit.common.BaseModel;
import com.skippit.common.Status;
import com.skippit.common.Translation;
import com.skippit.nausys.NausysMappings.Mapping;
import com.skippit.nausys.dto.*;
import com.skippit.yacht.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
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

    public CatalogueSyncService(NausysMappings mappings) {
        this.mappings = mappings;
    }

    public void syncSailTypes(List<NAUSYS_RestSailType> sailTypes) {
        upsert(NausysMappings.SAIL_TYPE, sailTypes, NAUSYS_RestSailType::getId, SailType::new,
                SailType.class, sailType -> english(sailType.getName()), dto -> english(dto.getName()),
                (sailType, dto) -> sailType.setName(TransformTranslation.fromNausys(dto.getName())));
    }

    public void syncSteeringTypes(List<NAUSYS_RestSteeringType> steeringTypes) {
        upsert(NausysMappings.STEERING_TYPE, steeringTypes, NAUSYS_RestSteeringType::getId, SteeringType::new,
                SteeringType.class, steeringType -> english(steeringType.getName()), dto -> english(dto.getName()),
                (steeringType, dto) -> steeringType.setName(TransformTranslation.fromNausys(dto.getName())));
    }

    public void syncYachtCategories(List<NAUSYS_RestYachtCategory> categories) {
        upsert(NausysMappings.YACHT_CATEGORY, categories, NAUSYS_RestYachtCategory::getId, YachtCategory::new,
                YachtCategory.class, category -> english(category.getName()), dto -> english(dto.getName()),
                (category, dto) -> category.setName(TransformTranslation.fromNausys(dto.getName())));
    }

    public void syncYachtBuilders(List<NAUSYS_RestYachtBuilder> builders) {
        upsert(NausysMappings.YACHT_BUILDER, builders, NAUSYS_RestYachtBuilder::getId, YachtBuilder::new,
                YachtBuilder.class, builder -> normalized(builder.getName()), dto -> normalized(dto.getName()),
                (builder, dto) -> builder.setName(dto.getName()));
    }

    public void syncYachtModels(List<NAUSYS_RestYachtModel> models) {
        Map<Long, YachtCategory> categories = mappings.find(NausysMappings.YACHT_CATEGORY);
        Map<Long, YachtBuilder> builders = mappings.find(NausysMappings.YACHT_BUILDER);
        upsert(NausysMappings.YACHT_MODEL, models, NAUSYS_RestYachtModel::getId, YachtModel::new, YachtModel.class, null, null, (model, dto) -> {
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
                EquipmentCategory.class, category -> english(category.getName()), dto -> english(dto.getName()),
                (category, dto) -> category.setName(TransformTranslation.fromNausys(dto.getName())));
    }

    public void syncEquipment(List<NAUSYS_RestEquipment> equipment) {
        Map<Long, EquipmentCategory> categories = mappings.find(NausysMappings.EQUIPMENT_CATEGORY);
        upsert(NausysMappings.EQUIPMENT, equipment, NAUSYS_RestEquipment::getId, Equipment::new,
                Equipment.class, item -> english(item.getName()), dto -> english(dto.getName()), (item, dto) -> {
            item.setName(TransformTranslation.fromNausys(dto.getName()));
            item.setEquipmentCategory(categories.get(dto.getCategoryId()));
        });
    }

    private <D, E extends BaseModel> void upsert(
            Mapping<E> mapping,
            List<D> items,
            Function<D, Long> externalId,
            Supplier<E> create,
            Class<E> type,
            Function<E, String> localName,
            Function<D, String> suppliedName,
            BiConsumer<E, D> copy
    ) {
        Map<Long, E> existing = mappings.find(mapping);
        Map<Long, E> added = new HashMap<>();
        Map<String, E> unmapped = localName == null ? new HashMap<>() : unmapped(type, existing.values(), localName);
        for (D item : items) {
            Long id = externalId.apply(item);
            E entity = existing.containsKey(id) ? existing.get(id) : added.computeIfAbsent(id, newId -> {
                String name = suppliedName == null ? null : suppliedName.apply(item);
                E local = name == null ? null : unmapped.remove(name);
                return local != null ? local : create.get();
            });
            copy.accept(entity, item);
        }
        added.values().stream().filter(entity -> entity.getId() == null).forEach(entity -> {
            entity.setStatus(Status.ACTIVE);
            entityManager.persist(entity);
        });
        entityManager.flush();
        mappings.save(mapping, added.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().getId())));
    }

    private <E extends BaseModel> Map<String, E> unmapped(Class<E> type, Collection<E> mapped, Function<E, String> localName) {
        Set<Long> mappedIds = mapped.stream().map(BaseModel::getId).collect(Collectors.toSet());
        Map<String, E> found = new HashMap<>();
        entityManager.createQuery("select e from " + type.getSimpleName() + " e order by e.id", type).getResultList().stream()
                .filter(entity -> !mappedIds.contains(entity.getId()))
                .forEach(entity -> {
                    String name = localName.apply(entity);
                    if (name != null) found.putIfAbsent(name, entity);
                });
        return found;
    }

    private static String english(Translation name) {
        return name == null ? null : normalized(name.get(Locale.ENGLISH));
    }

    private static String english(NAUSYS_RestInternationalText name) {
        return name == null ? null : normalized(name.getTextEN());
    }

    private static String normalized(String name) {
        return name == null || name.isBlank() ? null : name.trim().toLowerCase(Locale.ROOT);
    }
}
