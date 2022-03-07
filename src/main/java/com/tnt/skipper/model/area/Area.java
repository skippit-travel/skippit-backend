package com.tnt.skipper.model.area;

import com.tnt.skipper.model.base.BaseModel;
import lombok.*;
import org.hibernate.Hibernate;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;
import java.util.Objects;

/**
 *
 * @author TnT
 *
 */
@Getter
@Setter
@ToString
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

	@Column
	private String keywords;

	@Column(name = "order_no")
	private Integer order;

	@Column(name = "is_port")
	private Boolean isPort;

	@ManyToOne(cascade = {CascadeType.DETACH})
	@JoinColumn(name = "area_group_fk")
	private AreaGroup areaGroup;

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
		Area area = (Area) o;
		return Objects.equals(id, area.id);
	}

	@Override
	public int hashCode() {
		return 0;
	}
}
