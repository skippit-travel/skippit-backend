package com.skippit.model.product.yacht;

import com.skippit.model.location.Location;
import com.skippit.model.product.Product;
import com.skippit.model.product.ProductType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@Entity
@Table(name = "skp_yacht")
@DiscriminatorValue(ProductType.YACHT_DISCRIMINATOR)
public class Yacht extends Product {

    @Column
    private String name;

    //
    // Yacht Model properties
    // ======================
    private Float draught; // aka draft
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

    private LocalTime checkInTime;
    private LocalTime checkOutTime;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private List<DayOfWeek> checkInDays;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private List<DayOfWeek> checkOutDays;

    private String mainImage;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private List<YachtImage> images;

    @ManyToOne
    @JoinColumn(name = "model_fk")
    private YachtModel model;

    @ManyToOne
    @JoinColumn(name = "sail_type_fk")
    private SailType sailType;

    @ManyToOne
    @JoinColumn(name = "steering_type_fk")
    private SteeringType steeringType;

    @ManyToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY)
    @JoinTable(
        name = "skp_yacht_equipment_assoc",
        joinColumns = @JoinColumn(name = "yacht_fk", referencedColumnName = "id"),
        inverseJoinColumns = @JoinColumn(name = "equipment_fk", referencedColumnName = "id")
    )
    private List<Equipment> equipment;

    @ManyToOne
    @JoinColumn(name = "location_fk")
    private Location location;
}
