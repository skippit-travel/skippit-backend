package com.skippit.model.product.yacht;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.skippit.model.base.BaseModel;
import com.skippit.model.base.Translation;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ycht_equipment", indexes = {
    @Index(columnList = "id", name = "ycht_equipment_id_idx"),
    @Index(columnList = "equipment_category_fk", name = "ycht_equipment_equipment_category_fk_idx")
})
public class Equipment extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ycht_equipment_generator")
    @SequenceGenerator(name = "ycht_equipment_generator", sequenceName = "ycht_equipment_seq")
    @Column(name = "id", insertable = false, updatable = false)
    private Long id;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation name;

    @ManyToOne(cascade = {CascadeType.DETACH})
    @JoinColumn(name = "equipment_category_fk")
    private EquipmentCategory equipmentCategory;

    @Override
    @JsonIgnore
    public Long getId() {
        return id;
    }
}
