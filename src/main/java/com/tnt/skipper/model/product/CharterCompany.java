package com.tnt.skipper.model.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "skp_charter_company", indexes = {
//        @Index(columnList = "id", name = "yacht_id_idx"),
        @Index(columnList = "nausys_id", name = "charter_company_nausys_id_idx"),
        @Index(columnList = "country_fk", name = "charter_company_country_fk_idx")
})
public class CharterCompany extends BaseModel {

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    private String name;
    private String companyName;
    private String address;
    private String city;
    private String zip;
    private String phone;
    private String fax;
    private String mobile;
    private String vatcode;
    private String web;
    private String email;
    private Boolean pac;

    @ManyToOne
    @JoinColumn(name = "country_fk")
    private Country country;

    // TODO: Add bankAccounts from NAUSYS_RestCharterCompany

    @Override
    @JsonIgnore
    public Long getId() {
        return nausysId;
    }
}
