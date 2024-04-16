package com.tnt.skipper.model.admin;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_settings", indexes = {
    @Index(columnList = "id", name = "skp_settings_id_idx"),
})
public class SkippitSettings extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    private Integer vat = 24;
    private Integer commission = 10;

    @Column(name = "commission_type")
    private CommissionType commissionType = CommissionType.PERCENTAGE;

    @Column(name = "skip_payment")
    private Boolean skipPayment = false;
}