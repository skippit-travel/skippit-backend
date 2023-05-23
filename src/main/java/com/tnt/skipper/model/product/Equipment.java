package com.tnt.skipper.model.product;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_equipment", indexes = {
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

    private String name;

    @ManyToOne(cascade = {CascadeType.DETACH})
    @JoinColumn(name = "equipment_category_fk")
    private EquipmentCategory equipmentCategory;

    @Override
    public Long getId() {
        return nausysId;
    }
}
