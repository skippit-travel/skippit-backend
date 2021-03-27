package com.tnt.skipper.model.area;

import com.tnt.skipper.model.base.BaseModel;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.hibernate.annotations.Where;

import javax.persistence.*;
import java.util.Set;

/**
 *
 * @author TnT
 *
 */
@Entity
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true, exclude = {"areas"})
@ToString(exclude = {"areas"})
@Table(name = "skp_area_group", indexes = {
		@Index(columnList = "id", name = "area_group_id_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "area_group_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class AreaGroup extends BaseModel {

	@Column
	private String code;

	/**
	 * Constructor
	 *
	 * @param id The AreaGroup id
	 * @param code The AreaGroup code
	 */
	public AreaGroup(Long id, String code) {
		this.id = id;
		this.code = code;
	}

	@OneToMany(cascade = CascadeType.DETACH, fetch = FetchType.LAZY, mappedBy = "areaGroup")
	@Where(clause = "status = 'ACTIVE'")
	private Set<Area> areas;
}
