package com.skippit.model.location;

import com.skippit.model.product.BookingManagerSource;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
@Entity
@Table(name = "skp_region_mapping", indexes = {
    @Index(columnList = "region_fk,external_region_id,source", name = "skp_region_mapping_idx")
})
public class RegionMapping {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("regionFk")
    @JoinColumn(name = "region_fk")
    private Region region;

    @NotNull
    @Column(name = "external_region_id", insertable = false, updatable = false)
    private Long externalRegionId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "source", insertable = false, updatable = false)
    private BookingManagerSource source;

    @Getter
    @Setter
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "region_fk")
        private Long regionFk;

        @Column(name = "external_region_id")
        private Long externalRegionId;

        @Enumerated(EnumType.STRING)
        private BookingManagerSource source;
    }
}
