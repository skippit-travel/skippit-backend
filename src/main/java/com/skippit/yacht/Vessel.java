package com.skippit.yacht;

import com.skippit.common.BaseModel;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_vessel")
public class Vessel extends BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_vessel_generator")
    @SequenceGenerator(name = "skp_vessel_generator", sequenceName = "skp_vessel_seq")
    private Long id;

    private String name;

    @ManyToOne
    @JoinColumn(name = "model_fk")
    private YachtModel model;

    @ManyToOne
    @JoinColumn(name = "sail_type_fk")
    private SailType sailType;

    @ManyToOne
    @JoinColumn(name = "steering_type_fk")
    private SteeringType steeringType;

    private Float draught;
    private Float enginePower;
    private Long genoaTypeId;
    private Integer fuelTank;
    private Integer waterTank;
    private Integer wc;
    private Integer cabins;
    private Integer berths;

    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "skp_vessel_equipment", joinColumns = @JoinColumn(name = "vessel_fk"))
    private List<VesselEquipment> equipment = new ArrayList<>();
}
