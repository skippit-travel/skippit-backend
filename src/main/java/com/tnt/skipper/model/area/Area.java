package com.tnt.skipper.model.area;

import com.tnt.skipper.model.base.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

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
@Table(name = "skpr_area", indexes = {
		@Index(columnList = "id", name = "skpr_area_id_idx"),
		@Index(columnList = "area_group_fk", name = "skpr_area_area_group_fk_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@org.hibernate.annotations.Parameter(name = "sequence_name", value = "skpr_area_id_seq"),
				@org.hibernate.annotations.Parameter(name = "initial_value", value = "1"),
				@org.hibernate.annotations.Parameter(name = "increment_size", value = "1")
		}
)
public class Area extends BaseModel {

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
