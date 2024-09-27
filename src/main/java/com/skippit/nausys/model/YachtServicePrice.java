package com.skippit.nausys.model;

import com.skippit.model.base.Translation;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "nss_yacht_service_price", indexes = {
        @Index(columnList = "yacht_fk,season_fk,charter_base_fk,location_fk", name = "yacht_service_price_yacht_season_idx"),
        @Index(columnList = "nausys_id", name = "yacht_service_price_nausys_id_idx"),
        @Index(columnList = "service_fk", name = "yacht_service_price_service_fk_idx"),
        @Index(columnList = "price_measure_fk", name = "yacht_service_price_price_measure_fk_idx")
})
public class YachtServicePrice {

    @ManyToOne
    @JoinColumn(name = "yacht_fk", referencedColumnName = "yacht_fk")
    @JoinColumn(name = "season_fk", referencedColumnName = "season_fk")
    @JoinColumn(name = "charter_base_fk", referencedColumnName = "charter_base_fk")
    @JoinColumn(name = "location_fk", referencedColumnName = "location_fk")
    private YachtSeason yachtSeason;

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    private String amount;
    private String currency;
    private Boolean obligatory;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation description;

    @Column(name = "amount_is_percentage")
    private Boolean amountIsPercentage;

    @Enumerated(EnumType.STRING)
    private CalculationType calculationType;

    @Enumerated(EnumType.STRING)
    private PercentageCalculationType percentageCalculationType;

    @Column(name = "valied_period_from")
    private LocalDate validPeriodFrom;

    @Column(name = "valied_period_to")
    private LocalDate validPeriodTo;

    @Column(name = "valied_min_pax")
    private String validMinPax;

    @Column(name = "valied_max_pax")
    private String validMaxPax;

    @Column(name = "minimum_price")
    private String minimumPrice;

    @Column(name = "min_duration")
    private Integer minDuration;

    @Column(name = "max_duration")
    private Integer maxDuration;

    @Column(name = "on_request_only")
    private Boolean onRequestOnly;

    @ManyToOne
    @JoinColumn(name = "service_fk")
    private ExtraService service;

    @ManyToOne
    @JoinColumn(name = "price_measure_fk")
    private PriceMeasure priceMeasure;

    @Type(JsonType.class)
    @Basic(fetch = FetchType.LAZY)
    @Column(columnDefinition = "jsonb", name = "valid_for_bases")
    private List<Long> validForBases;
}
