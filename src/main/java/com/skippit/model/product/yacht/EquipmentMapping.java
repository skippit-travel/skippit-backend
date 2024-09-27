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
@Table(name = "ycht_equipment_mapping", indexes = {
    @Index(columnList = "equipment_fk,external_equipment_id,source", name = "ycht_equipment_mapping_idx")
})
public class EquipmentMapping {

    @EmbeddedId
    private ID id;

    @NonNull
    @ManyToOne
    @MapsId("equipmentFk")
    @JoinColumn(name = "equipment_fk")
    private Equipment equipment;

    @NotNull
    @Column(name = "external_equipment_id")
    private Long externalEquipmentId;

    @NotNull
    @Enumerated(EnumType.STRING)
    private BookingManagerSource source;

    @Getter
    @Setter
    @Embeddable
    public static class ID implements Serializable {

        @Column(name = "equipment_fk")
        private Long equipmentFk;

        @Column(name = "external_equipment_id", insertable = false, updatable = false)
        private Long externalEquipmentId;

        @Enumerated(EnumType.STRING)
        @Column(name = "source", insertable = false, updatable = false)
        private BookingManagerSource source;
    }
}
