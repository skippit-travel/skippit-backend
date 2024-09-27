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
@Table(name = "ycht_steering_type_mapping", indexes = {
    @Index(columnList = "steering_type_fk,external_steering_type_id,source", name = "ycht_steering_type_mapping_idx")
})
public class SteeringTypeMapping {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("steeringTypeFk")
    @JoinColumn(name = "steering_type_fk")
    private SteeringType steeringType;

    @NotNull
    @Column(name = "external_steering_type_id")
    private Long externalSteeringTypeId;

    @NotNull
    @Enumerated(EnumType.STRING)
    private BookingManagerSource source;

    @Getter
    @Setter
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "steering_type_fk")
        private Long steeringTypeFk;

        @Column(name = "external_steering_type_id", insertable = false, updatable = false)
        private Long externalSteeringTypeId;

        @Enumerated(EnumType.STRING)
        @Column(name = "source", insertable = false, updatable = false)
        private BookingManagerSource source;
    }
}
