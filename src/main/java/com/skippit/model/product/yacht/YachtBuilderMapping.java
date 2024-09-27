package com.skippit.model.product.yacht;

import com.skippit.model.product.BookingManagerSource;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
@Entity
@Table(name = "ycht_builder_mapping", indexes = {
    @Index(columnList = "builder_fk,external_builder_id,source", name = "ycht_builder_mapping_idx")
})
public class YachtBuilderMapping {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("builderFk")
    @JoinColumn(name = "builder_fk")
    private YachtBuilder builder;

    @NotNull
    @Column(name = "external_builder_id")
    private Long externalBuilderId;

    @NotNull
    private BookingManagerSource source;

    @Getter
    @Setter
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "builder_fk")
        private Long builderFk;

        @Column(name = "external_builder_id", insertable = false, updatable = false)
        private Long externalBuilderId;

        @Enumerated(EnumType.STRING)
        @Column(name = "source", insertable = false, updatable = false)
        private BookingManagerSource source;
    }
}
