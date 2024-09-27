package com.skippit.model.product.yacht;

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
@Table(name = "skp_yacht_equipment_assoc", indexes = {
    @Index(columnList = "yacht_fk,equipment_fk", name = "skp_yacht_equipment_assoc_idx"),
    @Index(columnList = "yacht_fk", name = "skp_yacht_equipment_assoc_yacht_fk_idx"),
    @Index(columnList = "equipment_fk", name = "skp_yacht_equipment_assoc_equipment_fk_idx")
})
public class YachtEquipmentAssoc {

    @EmbeddedId
    private ID id;

    private Integer quantity;

    @NonNull
    @ManyToOne
    @MapsId("yachtFk")
    @JoinColumn(name = "yacht_fk")
    private Yacht yacht;

    @NonNull
    @ManyToOne
    @MapsId("equipmentFk")
    @JoinColumn(name = "equipment_fk")
    private Equipment equipment;

    @Setter
    @Builder
    @Embeddable
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ID implements Serializable {

        @Column(name = "yacht_fk")
        private Long yachtFk;

        @Column(name = "equipment_fk")
        private Long equipmentFk;
    }
}
