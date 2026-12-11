package com.skippit.nausys;

import com.skippit.common.BaseModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
@Table(name = "nss_charter_company")
public class NssCharterCompany extends BaseModel {
    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    private String name;

    private String phone;

    private String email;

    @Override
    public Long getId() {
        return nausysId;
    }
}
