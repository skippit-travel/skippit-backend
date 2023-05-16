package com.tnt.skipper.model.product;

import com.tnt.skipper.model.area.Area;
import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Where;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_equipment_category", indexes = {
//        @Index(columnList = "id", name = "equipment_category_id_idx"),
        @Index(columnList = "nausys_id", name = "equipment_category_nausysId_idx")
})
public class EquipmentCategory extends BaseModel {

//    @Id
//    @Column
//    @GeneratedValue(strategy = GenerationType.SEQUENCE)
//    protected Long id;

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    private String name;

    @OneToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "equipmentCategory")
//    @Where(clause = "status = 'ACTIVE'")
    private List<Equipment> equipment;

    @Override
    public Long getId() {
        return nausysId;
    }
}
