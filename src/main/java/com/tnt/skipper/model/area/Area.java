package com.tnt.skipper.model.area;

import com.tnt.skipper.model.base.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;

/**
 *
 * @author TnT
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@Entity
@Table(name = "skp_area", indexes = {
		@Index(columnList = "id", name = "area_id_idx"),
		@Index(columnList = "area_group_fk", name = "area_area_group_fk_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "area_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class Area extends BaseModel {

	@Column
	private String code;

	/**
	 * Constructor
	 *
	 * @param id The area id
	 * @param code Area code
	 * @param areaGroup AreaGroup where it belongs
	 */
	public Area(Long id, String code, AreaGroup areaGroup) {
		this.id = id;
		this.code = code;
		this.areaGroup = areaGroup;
	}

	@ManyToOne(cascade = {CascadeType.DETACH})
	@JoinColumn(name = "area_group_fk")
	private AreaGroup areaGroup;
}
