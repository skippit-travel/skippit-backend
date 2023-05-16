package com.tnt.skipper.model.product;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.user.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_yacht", indexes = {
//        @Index(columnList = "id", name = "yacht_id_idx"),
        @Index(columnList = "nausys_id", name = "yacht_nausys_id_idx")
})
public class Yacht extends BaseModel {

//    @Id
//    @Column
//    @GeneratedValue(strategy = GenerationType.SEQUENCE)
//    protected Long id;

    @Id
    @Column(name = "nausys_id")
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

    @ManyToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY)
    @JoinTable(
            name = "skp_yacht_equipment_assoc",
            joinColumns = @JoinColumn(name = "yacht_fk", referencedColumnName = "nausys_id"),
            inverseJoinColumns = @JoinColumn(name = "equipment_fk", referencedColumnName = "nausys_id")
    )
    private List<Equipment> equipment;

    @Override
    public Long getId() {
        return nausysId;
    }
}
