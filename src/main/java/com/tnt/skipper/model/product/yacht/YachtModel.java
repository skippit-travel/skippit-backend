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
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_yacht_model", indexes = {
//        @Index(columnList = "id", name = "yacht_id_idx"),
        @Index(columnList = "nausys_id", name = "yacht_model_nausys_id_idx")
})
public class YachtModel extends BaseModel {

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    private String name;
    private Float beam; // aka width
    private Float length; // aka loa(length overall)
    private Float draught; // aka draft
    private Integer fuelTank;
    private Integer waterTank;
    private Integer wc;
    private Integer cabins;
    private Integer displacement;

    @ManyToOne
    @JoinColumn(name = "category_fk")
    private YachtCategory category;

    @ManyToOne
    @JoinColumn(name = "builder_fk")
    private YachtBuilder builder;

    @Override
    public Long getId() {
        return nausysId;
    }

//    private Float enginePower;
//    private Long sailTypeId;
//    private Long genoaTypeId;
//    private Integer berths;
//    private Integer maxPersons;
}
