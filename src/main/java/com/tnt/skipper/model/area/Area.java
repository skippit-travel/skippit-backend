package com.tnt.skipper.model.area;

import com.tnt.skipper.model.base.BaseModel;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 *
 * @author TnT
 *
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "skp_area", indexes = {
    @Index(columnList = "id", name = "area_id_idx"),
    @Index(columnList = "area_group_fk", name = "area_area_group_fk_idx")
})
public class Area extends BaseModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "skp_area_generator")
    @SequenceGenerator(name = "skp_area_generator", sequenceName = "skp_area_seq")
    @Column(name = "id", insertable = false, updatable = false)
    protected Long id;

	@Column
	private String code;

	@Column
	private String keywords;

	@Column(name = "order_no")
	private Integer order;

	@Column(name = "is_port")
	private Boolean isPort;

	@ManyToOne(cascade = {CascadeType.DETACH})
	@JoinColumn(name = "area_group_fk")
	private AreaGroup areaGroup;
}
