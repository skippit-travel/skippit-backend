package com.tnt.skipper.model.product;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_yacht", indexes = {
        @Index(columnList = "id", name = "yacht_id_idx")
})
public class Yacht extends BaseModel {

//    @Id
//    @Column
//    @GeneratedValue(strategy = GenerationType.SEQUENCE)
//    protected Long id;

    @Id
    private Long nausysId;
    private String name;

    //
    // Yacht Model properties
    // ======================
    private Long modelId;

    // aka width
    private Float beam;

    // aka loa(length overall)
    private Float length;

    // aka draft
    private Float draught;
    private Float enginePower;
    private Long sailTypeId;
    private Long genoaTypeId;

    private Integer fuelTank;
    private Integer waterTank;
    private Integer wc;
    private Integer cabins;
    private Integer berths;
    private Integer maxPersons;
    // ==========================
    // End Yacht Model properties
    //

    private LocalTime checkInTime;
    private LocalTime checkOutTime;

    @Enumerated(EnumType.STRING)
    private DayOfWeek checkInDay;

    @Enumerated(EnumType.STRING)
    private DayOfWeek checkOutDay;

    private String mainImage;
//    private List<String> images;

    @Override
    public Long getId() {
        return nausysId;
    }
}
