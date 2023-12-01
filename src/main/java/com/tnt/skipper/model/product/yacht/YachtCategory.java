package com.tnt.skipper.model.product.yacht;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_yacht_category", indexes = {
//        @Index(columnList = "id", name = "yacht_id_idx"),
        @Index(columnList = "nausys_id", name = "yacht_category_nausys_id_idx")
})
public class YachtCategory extends BaseModel {

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    private String name;

    @Override
    public Long getId() {
        return nausysId;
    }
}
