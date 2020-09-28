package com.tnt.skipper.model.licence;

import com.tnt.skipper.model.base.BaseModel;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.Entity;
import javax.persistence.Index;
import javax.persistence.Table;

/**
 *
 * @author TnT
 *
 */
@NoArgsConstructor
@Entity
@Table(name = "skpr_licence", indexes = {
		@Index(columnList = "id", name = "skpr_licence_id_idx")
})
@GenericGenerator(
		name = "SEQ_STORE",
		strategy = "org.hibernate.id.enhanced.SequenceStyleGenerator",
		parameters = {
				@Parameter(name = "sequence_name", value = "skpr_licence_id_seq"),
				@Parameter(name = "initial_value", value = "1"),
				@Parameter(name = "increment_size", value = "1")
		}
)
public class Licence extends BaseModel {

	/**
	 * Constructor
	 *
	 * @param id The licence id
	 * @param code The licence code
	 * @param descr The licence description
	 */
	public Licence(Long id, String code, String descr) {
		this.id = id;
		this.code = code;
		this.descr = descr;
	}
}
