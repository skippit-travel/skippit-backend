package com.skippit.nausys.model;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor(force = true)
@AllArgsConstructor
@Entity
@Table(name = "nss_yacht_season", indexes = {
        @Index(columnList = "yacht_fk,season_fk,charter_base_fk,location_fk", name = "yacht_season_idx"),
        @Index(columnList = "yacht_fk", name = "yacht_season_yacht_fk_idx"),
        @Index(columnList = "season_fk", name = "yacht_season_season_fk_idx"),
        @Index(columnList = "charter_base_fk", name = "yacht_season_charter_base_fk_idx"),
        @Index(columnList = "location_fk", name = "yacht_season_location_fk_idx"),
})
public class YachtSeason implements Serializable {

    @EmbeddedId
    private ID id;

    @ManyToOne
    @MapsId("yachtFk")
    @JoinColumn(name = "yacht_fk")
    private NssYacht nssYacht;

    @ManyToOne
    @MapsId("seasonFk")
    @JoinColumn(name = "season_fk")
    private Season season;

    @ManyToOne
    @MapsId("charterBaseFk")
    @JoinColumn(name = "charter_base_fk")
    private CharterBase  base;

    @ManyToOne
    @MapsId("locationFk")
    @JoinColumn(name = "location_fk")
    private NssLocation location;

    @OneToMany(mappedBy = "yachtSeason", fetch = FetchType.LAZY)
    private List<NssYachtPrice> prices;

    @OneToMany(mappedBy = "yachtSeason", fetch = FetchType.LAZY)
    private List<YachtServicePrice> services;

    @OneToMany(mappedBy = "yachtSeason", fetch = FetchType.LAZY)
    private List<YachtAdditionalEquipmentPrice> additionalYachtEquipment;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "yacht_fk")
        private Long yachtFk;

        @Column(name = "season_fk")
        private Long seasonFk;

        @Column(name = "charter_base_fk")
        private Long charterBaseFk;

        @Column(name = "location_fk")
        private Long locationFk;
    }
}
