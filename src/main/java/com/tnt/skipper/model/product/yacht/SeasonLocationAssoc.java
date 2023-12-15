package com.tnt.skipper.model.product.yacht;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor(force = true)
@AllArgsConstructor
@Entity
@Table(name = "nss_season_location_assoc", indexes = {
        @Index(columnList = "season_fk,location_fk", name = "season_location_assoc_idx"),
        @Index(columnList = "season_fk", name = "season_location_assoc_season_fk_idx"),
        @Index(columnList = "location_fk", name = "season_location_assoc_location_fk_idx"),
})
public class SeasonLocationAssoc {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("seasonFk")
    @JoinColumn(name = "season_fk")
    private Season season;

    @NonNull
    @ManyToOne
    @MapsId("locationFk")
    @JoinColumn(name = "location_fk")
    private Location location;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "seasonFk")
        private Long seasonFk;

        @Column(name = "locationFk")
        private Long locationFk;
    }
}
