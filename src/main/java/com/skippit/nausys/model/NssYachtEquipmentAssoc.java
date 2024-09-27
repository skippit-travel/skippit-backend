package com.skippit.nausys.model;

import jakarta.persistence.*;
import lombok.*;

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
@Table(name = "nss_yacht_equipment_assoc", indexes = {
//        @Index(columnList = "yacht_fk,equipment_fk", name = "yacht_equipment_assoc_idx"),
        @Index(columnList = "nausys_id", name = "yacht_equipment_assoc_nausys_id_idx"),
        @Index(columnList = "yacht_fk", name = "yacht_equipment_assoc_yacht_fk_idx"),
        @Index(columnList = "equipment_fk", name = "yacht_equipment_assoc_equipment_fk_idx")
})
public class NssYachtEquipmentAssoc {

    @Id
    @Column(name = "nausys_id")
    private Long nausysId;

    private Integer quantity;

    @NonNull
    @ManyToOne
    @JoinColumn(name = "yacht_fk")
    private NssYacht nssYacht;

    @NonNull
    @ManyToOne
    @JoinColumn(name = "equipment_fk")
    private NssEquipment equipment;
}
