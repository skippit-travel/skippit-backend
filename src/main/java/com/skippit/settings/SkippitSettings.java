package com.skippit.settings;

import com.skippit.common.BaseModel;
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

    private Integer vat = 24;
    private Integer commission = 10;
    private CommissionType commissionType = CommissionType.PERCENTAGE;
    private Boolean skipPayment = false;

    private LocalDate highSeasonDateFrom;
    private LocalDate highSeasonDateTo;

    private Integer lowSeasonFullRefundDays = 60;
    private Integer lowSeasonPartialRefundDays = 30;
    private Integer highSeasonFullRefundDays = 90;
    private Integer highSeasonPartialRefundDays = 60;

    private Integer partialRefundPercent = 50;

    private Integer payoutDelayDays = 1;
}
