package com.skippit.model.product.crew.assoc;

import com.skippit.model.location.Region;
import com.skippit.model.product.crew.Crew;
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
@RequiredArgsConstructor
@NoArgsConstructor(force = true)
@ToString(exclude = {"crew", "region"})
@Entity
@Table(name = "skp_crew_region_assoc", indexes = {
        @Index(columnList = "crew_fk,region_fk", name = "skp_crew_region_assoc_idx"),
        @Index(columnList = "crew_fk", name = "skp_crew_region_assoc_crew_fk_idx"),
        @Index(columnList = "region_fk", name = "skp_crew_region_assoc_region_fk_idx"),
})
public class CrewRegionAssoc {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("crewFk")
    @JoinColumn(name = "crew_fk")
    private Crew crew;

    @NonNull
    @ManyToOne
    @MapsId("regionFk")
    @JoinColumn(name = "region_fk")
    private Region region;

    @Data
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "crew_fk")
        private Long crewFk;

        @Column(name = "region_fk")
        private Long regionFk;
    }
}
