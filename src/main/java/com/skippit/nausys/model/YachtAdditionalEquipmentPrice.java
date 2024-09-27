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

import java.util.List;

@Getter
@Setter
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "nss_yacht_additional_equipment_price", indexes = {
//        @Index(columnList = "id", name = "yacht_id_idx"),
        @Index(columnList = "yacht_fk,season_fk,charter_base_fk,location_fk", name = "yacht_additional_equipment_price_yacht_season_idx"),
        @Index(columnList = "nausys_id", name = "yacht_additional_equipment_price_nausys_id_idx"),
        @Index(columnList = "equipment_fk", name = "yacht_additional_equipment_price_equipment_fk_idx"),
        @Index(columnList = "price_measure_fk", name = "yacht_additional_equipment_price_price_measure_fk_idx")
})
public class YachtAdditionalEquipmentPrice {

    @ManyToOne
    @JoinColumn(name = "yacht_fk", referencedColumnName = "yacht_fk")
    @JoinColumn(name = "season_fk", referencedColumnName = "season_fk")
    @JoinColumn(name = "charter_base_fk", referencedColumnName = "charter_base_fk")
    @JoinColumn(name = "location_fk", referencedColumnName = "location_fk")
    private YachtSeason yachtSeason;

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    private Integer quantity;
    private String amount;
    private String currency;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation comment;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Basic(fetch = FetchType.LAZY)
    private Translation condition;

    @Column(name = "amount_is_percentage")
    private Boolean amountIsPercentage;

    @Enumerated(EnumType.STRING)
    private CalculationType calculationType;

    @Enumerated(EnumType.STRING)
    private PercentageCalculationType percentageCalculationType;

    @Column(name = "minimum_price")
    private String minimumPrice;

    @Column(name = "min_duration")
    private Integer minDuration;

    @Column(name = "max_duration")
    private Integer maxDuration;

    @ManyToOne
    @JoinColumn(name = "equipment_fk")
    private NssEquipment equipment;

    @ManyToOne
    @JoinColumn(name = "price_measure_fk")
    private PriceMeasure priceMeasure;

    @Type(JsonType.class)
    @Basic(fetch = FetchType.LAZY)
    @Column(columnDefinition = "jsonb", name = "valid_for_bases")
    private List<Long> validForBases;
}
