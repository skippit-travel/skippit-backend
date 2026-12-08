package com.skippit.nausys.model;

import com.skippit.model.base.BaseModel;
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
@Table(name = "nss_yacht_model", indexes = {
        @Index(columnList = "nausys_id", name = "yacht_model_nausys_id_idx")
})
public class NssYachtModel extends BaseModel {
    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    private String name;
    private Float beam;
    private Float length;
    private Float draught;
    private Integer fuelTank;
    private Integer waterTank;
    private Integer wc;
    private Integer cabins;
    private Integer displacement;

    @ManyToOne
    @JoinColumn(name = "category_fk")
    private NssYachtCategory category;

    @ManyToOne
    @JoinColumn(name = "builder_fk")
    private NssYachtBuilder builder;

    @Override
    public Long getId() {
        return nausysId;
    }
}
