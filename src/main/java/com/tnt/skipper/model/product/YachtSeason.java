package com.tnt.skipper.model.product;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Data
@Builder(toBuilder = true)
public class YachtSeason implements Serializable {

    @ManyToOne
    @JoinColumn(name = "season_fk")
    private Season season;

    @ManyToOne
    @JoinColumn(name = "charter_base_fk")
    private CharterBase base;

    @ManyToOne
    @JoinColumn(name = "location_fk")
    private Location location;
}
