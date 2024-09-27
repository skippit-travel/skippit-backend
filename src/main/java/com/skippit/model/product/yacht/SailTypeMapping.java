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
@Table(name = "ycht_sail_type_mapping", indexes = {
    @Index(columnList = "sail_type_fk,external_sail_type_id,source", name = "ycht_sail_type_mapping_idx")
})
public class SailTypeMapping {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("sailTypeFk")
    @JoinColumn(name = "sail_type_fk")
    private SailType sailType;

    @NotNull
    @Column(name = "external_sail_type_id")
    private Long externalSailTypeId;

    @NotNull
    @Enumerated(EnumType.STRING)
    private BookingManagerSource source;

    @Getter
    @Setter
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "sail_type_fk")
        private Long sailTypeFk;

        @Column(name = "external_sail_type_id", insertable = false, updatable = false)
        private Long externalSailTypeId;

        @Enumerated(EnumType.STRING)
        @Column(name = "source", insertable = false, updatable = false)
        private BookingManagerSource source;
    }
}
