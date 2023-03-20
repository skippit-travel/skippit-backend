package com.tnt.skipper.model.product;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author TnT
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_boat", indexes = {
    @Index(columnList = "id", name = "boat_id_idx")
})
public class Boat extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

    private Integer year;
    private Integer capacity;
    private Integer cabins;
    private Integer berths;
    private Integer toilets;
    private Integer length;
    private Integer beam;
    private Integer draft;
}
