package com.tnt.skipper.model.product;

import com.tnt.skipper.model.base.BaseModel;
import com.tnt.skipper.model.product.yacht.YachtCheckInPeriods;
import com.vladmihalcea.hibernate.type.json.JsonType;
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
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_yacht", indexes = {
//        @Index(columnList = "id", name = "yacht_id_idx"),
        @Index(columnList = "nausys_id", name = "yacht_nausys_id_idx"),
        @Index(columnList = "company_fk", name = "yacht_company_fk_idx"),
        @Index(columnList = "base_fk", name = "yacht_base_fk_idx"),
        @Index(columnList = "sail_type_fk", name = "yacht_sail_type_fk_idx"),
        @Index(columnList = "steering_type_fk", name = "yacht_steering_type_fk_idx"),
        @Index(columnList = "location_fk", name = "yacht_location_fk_idx"),
        @Index(columnList = "model_fk", name = "yacht_model_fk_idx")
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

    // aka draft
    private Float draught;
    private Float enginePower;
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

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb", name = "check_in_periods")
    @Basic(fetch = FetchType.LAZY)
    private List<YachtCheckInPeriods> checkInPeriods;

    private String mainImage;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private List<YachtImage> images;

    @ManyToOne
    @JoinColumn(name = "company_fk")
    private CharterCompany company;

    @ManyToOne
    @JoinColumn(name = "base_fk")
    private CharterBase base;

    @ManyToOne
    @JoinColumn(name = "sail_type_fk")
    private SailType sailType;

    @ManyToOne
    @JoinColumn(name = "steering_type_fk")
    private SteeringType steeringType;

    @ManyToOne
    @JoinColumn(name = "location_fk")
    private Location location;

    @ManyToOne
    @JoinColumn(name = "model_fk")
    private YachtModel model;

    @ManyToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY)
    @JoinTable(
            name = "skp_yacht_equipment_assoc",
            joinColumns = @JoinColumn(name = "yacht_fk", referencedColumnName = "nausys_id"),
            inverseJoinColumns = @JoinColumn(name = "equipment_fk", referencedColumnName = "nausys_id")
    )
    private List<Equipment> equipment;

//    @Type(JsonType.class)
//    @Column(columnDefinition = "jsonb", name = "season_specific_data")
//    @Basic(fetch = FetchType.LAZY)
    @OneToMany(mappedBy = "yacht", fetch = FetchType.LAZY)
    private List<YachtSeason> seasonSpecificData;

    @Override
    public Long getId() {
        return nausysId;
    }
}
