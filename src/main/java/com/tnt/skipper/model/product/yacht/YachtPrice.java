package com.tnt.skipper.model.product.yacht;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "nss_yacht_price", indexes = {
        @Index(columnList = "yacht_fk,season_fk,charter_base_fk,location_fk", name = "yacht_price_yacht_season_idx"),
        @Index(columnList = "nausys_id", name = "yacht_price_nausys_id_idx"),
})
public class YachtPrice {

    @ManyToOne
    @JoinColumn(name = "yacht_fk", referencedColumnName = "yacht_fk")
    @JoinColumn(name = "season_fk", referencedColumnName = "season_fk")
    @JoinColumn(name = "charter_base_fk", referencedColumnName = "charter_base_fk")
    @JoinColumn(name = "location_fk", referencedColumnName = "location_fk")
    private YachtSeason yachtSeason;

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    @Column(name = "date_from")
    private LocalDate dateFrom;

    @Column(name = "date_to")
    private LocalDate dateTo;

    private Float price;
    private String currency;
    private String type;

    @Type(JsonType.class)
    @Basic(fetch = FetchType.LAZY)
    @Column(columnDefinition = "jsonb", name = "location_ids")
    private List<Long> locationIds;
}
