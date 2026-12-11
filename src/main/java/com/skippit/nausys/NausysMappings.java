package com.skippit.nausys;

import com.skippit.common.BaseModel;
import com.skippit.location.Location;
import com.skippit.product.BookingManagerSource;
import com.skippit.yacht.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class NausysMappings {
    public record Mapping<E extends BaseModel>(Class<E> type, String table, String entityColumn, String externalColumn) {}

    public static final Mapping<Location> LOCATION = new Mapping<>(Location.class, "skp_location_mapping", "location_fk", "external_location_id");
    public static final Mapping<SailType> SAIL_TYPE = new Mapping<>(SailType.class, "ycht_sail_type_mapping", "sail_type_fk", "external_sail_type_id");
    public static final Mapping<SteeringType> STEERING_TYPE = new Mapping<>(SteeringType.class, "ycht_steering_type_mapping", "steering_type_fk", "external_steering_type_id");
    public static final Mapping<YachtCategory> YACHT_CATEGORY = new Mapping<>(YachtCategory.class, "ycht_category_mapping", "category_fk", "external_category_id");
    public static final Mapping<YachtBuilder> YACHT_BUILDER = new Mapping<>(YachtBuilder.class, "ycht_builder_mapping", "builder_fk", "external_builder_id");
    public static final Mapping<YachtModel> YACHT_MODEL = new Mapping<>(YachtModel.class, "ycht_model_mapping", "model_fk", "external_model_id");
    public static final Mapping<EquipmentCategory> EQUIPMENT_CATEGORY = new Mapping<>(EquipmentCategory.class, "ycht_equipment_category_mapping", "equipment_category_fk", "external_equipment_category_id");
    public static final Mapping<Equipment> EQUIPMENT = new Mapping<>(Equipment.class, "ycht_equipment_mapping", "equipment_fk", "external_equipment_id");

    private static final String SOURCE = BookingManagerSource.NAUSYS.name();

    @PersistenceContext
    private EntityManager entityManager;

    private final JdbcTemplate jdbc;

    public NausysMappings(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public <E extends BaseModel> Map<Long, E> find(Mapping<E> mapping) {
        Map<Long, Long> entityIds = jdbc.query(
                "select %s, %s from %s where source = ? order by 2".formatted(mapping.externalColumn(), mapping.entityColumn(), mapping.table()),
                (row, index) -> Map.entry(row.getLong(1), row.getLong(2)),
                SOURCE
        ).stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (first, duplicate) -> first));
        if (entityIds.isEmpty()) return Map.of();

        Map<Long, E> entities = entityManager
                .createQuery("select e from %s e where e.id in :ids".formatted(mapping.type().getSimpleName()), mapping.type())
                .setParameter("ids", entityIds.values())
                .getResultStream()
                .collect(Collectors.toMap(BaseModel::getId, Function.identity()));
        return entityIds.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entities.get(entry.getValue())));
    }

    public void save(Mapping<?> mapping, Map<Long, Long> entityIdsByExternalId) {
        List<Object[]> rows = entityIdsByExternalId.entrySet().stream()
                .map(entry -> new Object[] { entry.getValue(), entry.getKey(), SOURCE })
                .toList();
        jdbc.batchUpdate(
                "insert into %s (%s, %s, source) values (?, ?, ?)".formatted(mapping.table(), mapping.entityColumn(), mapping.externalColumn()),
                rows
        );
    }
}
