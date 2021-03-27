package com.tnt.skipper.model.licence;

import com.tnt.skipper.model.base.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Index;
import javax.persistence.Table;

/**
 *
 * @author TnT
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "skp_licence", indexes = {
		@Index(columnList = "id", name = "licence_id_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "licence_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class Licence extends BaseModel {

	@Column
	private String code;

	@Column
	private String description;

	/**
	 * Constructor
	 *
	 * @param id The licence id
	 * @param code The licence code
	 * @param description The licence description
	 */
	public Licence(Long id, String code, String description) {
		this.id = id;
		this.code = code;
		this.description = description;
	}
}
