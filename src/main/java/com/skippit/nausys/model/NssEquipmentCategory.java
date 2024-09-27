package com.skippit.nausys.model;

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

import java.util.List;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "nss_equipment_category", indexes = {
//        @Index(columnList = "id", name = "equipment_category_id_idx"),
        @Index(columnList = "nausys_id", name = "equipment_category_nausysId_idx")
})
public class NssEquipmentCategory extends BaseModel {

//    @Id
//    @Column
//    @GeneratedValue(strategy = GenerationType.SEQUENCE)
//    protected Long id;

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation name;

    @OneToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "equipmentCategory")
//    @Where(clause = "status = 'ACTIVE'")
    private List<NssEquipment> equipment;

    @Override
    @JsonIgnore
    public Long getId() {
        return nausysId;
    }
}
