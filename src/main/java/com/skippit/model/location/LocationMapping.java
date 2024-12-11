package com.skippit.model.location;

import com.skippit.model.product.BookingManagerSource;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@RequiredArgsConstructor
@Entity
@Table(name = "skp_location_mapping", indexes = {
    @Index(columnList = "location_fk,external_location_id,source", name = "skp_location_mapping_idx")
})
public class LocationMapping {

    @EmbeddedId
    private ID id;

    @NonNull
    @OneToOne
    @MapsId("locationFk")
    @JoinColumn(name = "location_fk")
    private Location location;

    @NotNull
    @Column(name = "external_location_id")
    private Long externalLocationId;

    @NotNull
    @Enumerated(EnumType.STRING)
    private BookingManagerSource source;

    @Getter
    @Setter
    @Builder
    @Embeddable
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ID implements Serializable {

        @Column(name = "location_fk")
        private Long locationFk;

        @Column(name = "external_location_id", insertable = false, updatable = false)
        private Long externalLocationId;

        @Enumerated(EnumType.STRING)
        @Column(name = "source", insertable = false, updatable = false)
        private BookingManagerSource source;
    }
}
