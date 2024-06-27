package com.tnt.skipper.model.product.yacht;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tnt.skipper.model.base.BaseModel;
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
@Table(name = "nss_equipment", indexes = {
//        @Index(columnList = "id", name = "equipment_id_idx"),
        @Index(columnList = "nausys_id", name = "equipment_nausysId_idx")
})
public class Equipment extends BaseModel {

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

    @ManyToOne(cascade = {CascadeType.DETACH})
    @JoinColumn(name = "equipment_category_fk")
    private EquipmentCategory equipmentCategory;

    @Override
    @JsonIgnore
    public Long getId() {
        return nausysId;
    }
}
