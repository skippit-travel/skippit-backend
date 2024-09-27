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
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ycht_equipment_category", indexes = {
        @Index(columnList = "id", name = "ycht_equipment_category_id_idx")
})
public class EquipmentCategory extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ycht_equipment_category_generator")
    @SequenceGenerator(name = "ycht_equipment_category_generator", sequenceName = "ycht_equipment_category_seq")
    @Column(name = "id", insertable = false, updatable = false)
    private Long id;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation name;

//    @OneToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "equipmentCategory")
////    @Where(clause = "status = 'ACTIVE'")
//    private List<Equipment> equipment;

    @Override
    @JsonIgnore
    public Long getId() {
        return id;
    }
}
