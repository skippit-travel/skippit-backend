package com.tnt.skipper.model.product.crew.assoc;

import com.tnt.skipper.model.product.crew.Crew;
import com.tnt.skipper.model.area.AreaGroup;
import lombok.*;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor(force = true)
@RequiredArgsConstructor
@ToString(exclude = {"crew", "areaGroup"})
@Entity
@Table(name = "skp_crew_area_group_assoc", indexes = {
        @Index(columnList = "crew_fk,area_group_fk", name = "crew_area_group_assoc_idx"),
        @Index(columnList = "crew_fk", name = "crew_area_group_assoc_crew_fk_idx"),
        @Index(columnList = "area_group_fk", name = "crew_area_group_assoc_area_group_fk_idx"),
})
public class CrewAreaGroupAssoc {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("crewFk")
    @JoinColumn(name = "crew_fk")
    private Crew crew;

    @NonNull
    @ManyToOne
    @MapsId("areaGroupFk")
    @JoinColumn(name = "area_group_fk")
    private AreaGroup areaGroup;

    @Data
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "crew_fk")
        private Long crewFk;

        @Column(name = "area_group_fk")
        private Long areaGroupFk;
    }
}
