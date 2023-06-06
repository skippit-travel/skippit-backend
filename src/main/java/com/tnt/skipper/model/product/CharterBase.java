package com.tnt.skipper.model.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalTime;

@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_charter_base", indexes = {
//        @Index(columnList = "id", name = "yacht_id_idx"),
        @Index(columnList = "nausys_id", name = "charter_base_nausys_id_idx"),
        @Index(columnList = "location_fk", name = "charter_base_company_fk_idx"),
        @Index(columnList = "company_fk", name = "charter_base_company_fk_idx")
})
public class CharterBase extends BaseModel {

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    @Column(name = "check_in_time")
    private LocalTime checkInTime;

    @Column(name = "check_out_time")
    private LocalTime checkOutTime;

    private Float latitude;
    private Float longitude;

    @Column(name = "base_manager_id")
    private Long baseManagerId;

    @Column(name = "domain_id")
    private Long domainId;

    @Column(name = "secondary_base")
    private Boolean secondaryBase;

    private Boolean disabled;

    @ManyToOne
    @JoinColumn(name = "location_fk")
    private Location location;

    @ManyToOne
    @JoinColumn(name = "company_fk")
    private CharterCompany company;

    @Override
    @JsonIgnore
    public Long getId() {
        return nausysId;
    }
}
