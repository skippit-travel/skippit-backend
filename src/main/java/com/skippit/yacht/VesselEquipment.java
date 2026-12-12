package com.skippit.yacht;

import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class VesselEquipment {
    @ManyToOne
    @JoinColumn(name = "equipment_fk")
    private Equipment equipment;

    private Integer quantity;
}
