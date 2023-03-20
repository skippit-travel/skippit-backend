package com.tnt.skipper.model.availability;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 *
 * @author TnT
 *
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_availability_item",
    indexes = {
        @Index(columnList = "id", name = "availability_item_id_idx"),
        @Index(columnList = "availability_fk", name = "availability_item_availability_fk_idx")
    })
public class AvailabilityItem extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

	@Column(name = "date")
	private LocalDate date;

	@ManyToOne
	@JoinColumn(name = "availability_fk")
	private Availability availability;
}
