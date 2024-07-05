package com.tnt.skipper.model.admin;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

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

    //
    // PRICING
    //
    private Integer vat = 24;
    private Integer commission = 10;
    private CommissionType commissionType = CommissionType.PERCENTAGE;
    private Boolean skipPayment = false;

    //
    // SEASON
    //
    private LocalDate highSeasonDateFrom;
    private LocalDate highSeasonDateTo;

    //
    // CANCELLATION
    //
    private Integer lowSeasonFullRefundDays = 60;
    private Integer lowSeasonPartialRefundDays = 30;
    private Integer highSeasonFullRefundDays = 90;
    private Integer highSeasonPartialRefundDays = 60;
}