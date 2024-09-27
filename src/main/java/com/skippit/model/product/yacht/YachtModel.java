package com.skippit.model.product.yacht;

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
@Table(name = "ycht_model", indexes = {
        @Index(columnList = "id", name = "ycht_model_idx"),
})
public class YachtModel extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "ycht_model_generator")
    @SequenceGenerator(name = "ycht_model_generator", sequenceName = "ycht_model_seq")
    @Column(name = "id", insertable = false, updatable = false)
    private Long id;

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
        return id;
    }

//    private Float enginePower;
//    private Long sailTypeId;
//    private Long genoaTypeId;
//    private Integer berths;
//    private Integer maxPersons;
}
